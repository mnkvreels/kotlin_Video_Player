import 'package:flutter/foundation.dart';
import 'package:flutter/services.dart';

import 'videoplayer_platform_interface.dart';

/// An implementation of [VideoplayerPlatform] that uses method channels.
class MethodChannelVideoplayer extends VideoplayerPlatform {
  /// The method channel used to interact with the native platform.
  @visibleForTesting
  final methodChannel = const MethodChannel('videoplayer');

  @override
  Future<String?> getPlatformVersion() async {
    final version = await methodChannel.invokeMethod<String>('getPlatformVersion');
    return version;
  }

  @override
  Future<void> create(String url, {bool autoplay = false}) async {
    // TODO: implement create
    print("Vreels Player#=> create setup url:$url autoplay $autoplay");
    final res = await methodChannel.invokeMethod<String>('createPlayer',{"url":url});
  }

  @override
  Future<void> dispose() async {
    // TODO: implement dispose
    print("Vreels Player#=> dispose setup");
  }

  @override
  Future<void> pause() async {
    // TODO: implement pause
    print("Vreels Player#=> pause setup");
  }

  @override
  Future<void> play() async {
    // TODO: implement play
    print("Vreels Player#=> play setup");
  }

  @override
  Future<void> seek(int millis) async {
    // TODO: implement seek
    print("Vreels Player#=> seek setup");
  }
  @override
  Future<bool> isPlaying() async {
    print("Vreels Player#=> isplaying setup");
    final res = await methodChannel.invokeMethod<bool>('isPlaying') ?? false;
    return res;
  }
}
