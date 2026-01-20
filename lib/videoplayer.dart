
import 'package:flutter/services.dart';

import 'videoplayer_platform_interface.dart';
import 'package:flutter/material.dart';

class Videoplayer {
  Future<String?> getPlatformVersion() {
    return VideoplayerPlatform.instance.getPlatformVersion();
  }
}

class NativeVideoView extends StatefulWidget {
  final List<String> urls;
  final bool autoplay;

  final void Function(int index)? onPlay;
  final void Function(int index)? onPause;
  final void Function(int index)? onBuffering;
  final void Function(int index)? onFirstFrame;
  final void Function(int index, String message)? onError;

  final void Function(NativeVideoController controller)? onCreated;

  const NativeVideoView({
    super.key,
    required this.urls,
    this.autoplay = true,
    this.onCreated,
    this.onPlay,
    this.onPause,
    this.onBuffering,
    this.onFirstFrame,
    this.onError,
  });

  @override
  State<NativeVideoView> createState() => _NativeVideoViewState();
}

class _NativeVideoViewState extends State<NativeVideoView> {
  @override
  Widget build(BuildContext context) {
    return AndroidView(
      viewType: 'reel_view',
      creationParams: {
        'urls': widget.urls,
        'autoplay': widget.autoplay,
      },
      creationParamsCodec: const StandardMessageCodec(),
      onPlatformViewCreated: (id) {
        final controller = NativeVideoController(id);

        controller.onPlay = widget.onPlay;
        controller.onPause = widget.onPause;
        controller.onBuffering = widget.onBuffering;
        controller.onFirstFrame = widget.onFirstFrame;
        controller.onError = widget.onError;

        widget.onCreated?.call(controller);
      },
    );
  }
}



class NativeVideoController {
  static const MethodChannel _channel = MethodChannel('videoplayer');

  final int id;

  void Function(int index)? onPlay;
  void Function(int index)? onPause;
  void Function(int index)? onBuffering;
  void Function(int index)? onFirstFrame;
  void Function(int index, String message)? onError;

  NativeVideoController(this.id) {
    _channel.setMethodCallHandler(_handleNativeCallback);
  }

  Future<void> _handleNativeCallback(MethodCall call) async {
    final args = Map<String, dynamic>.from(call.arguments ?? {});
    final int viewId = args['id'];

    // 🔥 Ignore events from other views
    if (viewId != id) return;

    final int index = args['index'] ?? 0;

    switch (call.method) {
      case 'onPlaybackChanged':
        final bool playing = args['playing'];
        playing ? onPlay?.call(index) : onPause?.call(index);
        break;

      case 'onBuffering':
        onBuffering?.call(index);
        break;

      case 'onFirstFrame':
        onFirstFrame?.call(index);
        break;

      case 'onError':
        onError?.call(index, args['message']);
        break;
    }
  }

  Future<void> playIndex(int index) =>
      _channel.invokeMethod('playIndex', {'id': id, 'index': index});

  Future<void> pause() =>
      _channel.invokeMethod('pause', {'id': id});

  Future<bool> isPlaying() async =>
      await _channel.invokeMethod('isPlaying', {'id': id});
}


