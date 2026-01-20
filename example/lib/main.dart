import 'dart:convert';

import 'package:flutter/material.dart';
import 'dart:async';
import 'package:http/http.dart' as http;
import 'package:flutter/services.dart';
import 'package:videoplayer/videoplayer.dart';

void main() {
  runApp(const MyApp());
}

class MyApp extends StatefulWidget {
  const MyApp({super.key});

  @override
  State<MyApp> createState() => _MyAppState();
}

class _MyAppState extends State<MyApp> {
  NativeVideoController? controller;

  @override
  void initState() {
    super.initState();
  }

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      home: Scaffold(
        appBar: AppBar(
          title: const Text('Video Player Test'),
        ),
        body: ReelsPage(),
      ),
    );
  }
}


class ReelsPage extends StatefulWidget {
  const ReelsPage({super.key});

  @override
  State<ReelsPage> createState() => _ReelsPageState();
}

class _ReelsPageState extends State<ReelsPage> {
  NativeVideoController? _controller;
  bool isPlaying = false;
  int presentIndex = 0;
  List<String> videoUrls = [];

  @override
  void initState() {
    // TODO: implement initState
    super.initState();
    fetchReccomandReels();
  }

  void fetchReccomandReels() async {
    var endPointGetReels = "https://production-explore-reels-gph2g7ghejagawf2.eastus-01.azurewebsites.net/recommend?user_id=27064&page=1&top_k=20";
    var request = http.Request('GET', Uri.parse(endPointGetReels));
    request.headers.addAll({
      'Authorization': 'Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJNYW5hc3dpNzciLCJpZCI6MjcwNjQsImlhdCI6MTc2NzYxMDIyMi44MjUwMSwiZXhwIjoxNzcwMjAyMjIyLjgyNTAxN30.115d6xS6bMn6HaQV1MQxnatl3J6r1dMwwuEG_6ei_bs',
      'Content-Type': 'application/json',
    });
    http.StreamedResponse response = await request.send();
    if (response.statusCode == 200 ||
        response.statusCode == 204 ||
        response.statusCode == 201){
      final resultData = await response.stream.bytesToString();
      Map<String, dynamic> decodedData = jsonDecode(resultData);
      setState(() {
        videoUrls = <String>[...decodedData['recommendations'].map((e)=> e['media'].toString()).toList()];
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: () {
        _controller?.isPlaying().then((value) {
          setState(() {
            isPlaying = value;
          });
          if(value){
            _controller?.pause();
          }
          else{
            _controller?.playIndex(presentIndex);
          }
        },);
      },
      child: Stack(
        children: [
          // Native video stays FIXED
          Positioned.fill(
            child: videoUrls.isEmpty? CircularProgressIndicator()
                :
            NativeVideoView(
              urls: videoUrls,
              autoplay: true,
              onCreated: (c) {
                print("###### create $c");
                _controller = c;
                _controller?.playIndex(0);
              },
              onPlay: (index) {
                print("###### play $index");
              },
              onPause: (index) {
                print("###### pause $index");
              },
              onBuffering: (index) {
                print("###### buffer $index");
              },
              onError: (index, message) {
                print("###### error $index $message");
              },
              onFirstFrame: (index) {
                print("###### frame $index");
              },
            ),
          ),

          // Flutter scrolls normally
          /*PageView.builder(
            scrollDirection: Axis.vertical,
            itemCount: widget.videoUrls.length,
            onPageChanged: (index) {
              _controller?.playIndex(index);
              setState(() {
                presentIndex = index;
                isPlaying = false;
              });
            },
            itemBuilder: (_, __) {
              return const SizedBox.expand();
            },
          ),*/
          if(isPlaying)
            Align(alignment: Alignment.center,child: Icon(Icons.play_circle,color: Colors.red,)),
        ],
      ),
    );
  }
}


