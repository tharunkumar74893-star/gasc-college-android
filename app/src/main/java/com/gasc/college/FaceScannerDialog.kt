package com.gasc.college

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import org.json.JSONArray

enum class FaceScanMode {
    ENROLL,
    VERIFY
}

private class FaceJsBridge(
    private val onStatusChange: (String) -> Unit,
    private val onReadyChange: (Boolean) -> Unit,
    private val onBusyChange: (Boolean) -> Unit,
    private val onEnrollResult: (List<Double>) -> Unit,
    private val onVerifyResult: (Double) -> Unit,
    private val onErrorMessage: (String) -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun onStatus(msg: String) {
        mainHandler.post { onStatusChange(msg) }
    }

    @JavascriptInterface
    fun onReady(ready: Boolean) {
        mainHandler.post { onReadyChange(ready) }
    }

    @JavascriptInterface
    fun onBusy(busy: Boolean) {
        mainHandler.post { onBusyChange(busy) }
    }

    @JavascriptInterface
    fun onEnrollSuccess(jsonArrayStr: String) {
        mainHandler.post {
            try {
                val arr = JSONArray(jsonArrayStr)
                if (arr.length() != 128) {
                    onErrorMessage("128D face descriptor kidaikkala. Thirumba try pannunga.")
                    onBusyChange(false)
                    return@post
                }
                val list = List(128) { i -> arr.getDouble(i) }
                onEnrollResult(list)
            } catch (e: Exception) {
                onErrorMessage("Descriptor error: ${e.message}")
                onBusyChange(false)
            }
        }
    }

    @JavascriptInterface
    fun onVerifySuccess(distance: Double) {
        mainHandler.post {
            if (distance < SupabaseConfig.FACE_MATCH_THRESHOLD) {
                onVerifyResult(distance)
            } else {
                onErrorMessage("Face mismatch ($distance >= ${SupabaseConfig.FACE_MATCH_THRESHOLD}).")
                onBusyChange(false)
            }
        }
    }

    @JavascriptInterface
    fun onError(msg: String) {
        mainHandler.post {
            onErrorMessage(msg)
            onBusyChange(false)
        }
    }
}

private fun buildFaceScannerHtml(mode: FaceScanMode, storedDescriptor: List<Double>?): String {
    val storedJson = if (mode == FaceScanMode.VERIFY && storedDescriptor != null && storedDescriptor.size == 128) {
        val arr = JSONArray()
        storedDescriptor.forEach { arr.put(it) }
        arr.toString()
    } else {
        "null"
    }
    val modeStr = mode.name
    val jsUrl = SupabaseConfig.FACE_API_JS_URL
    val modelUrl = SupabaseConfig.FACE_MODEL_URL
    val threshold = SupabaseConfig.FACE_MATCH_THRESHOLD

    return """
<!doctype html>
<html>
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1,user-scalable=no">
<style>
  html, body {
    margin: 0; padding: 0; background: #0B1929; color: #fff;
    font-family: sans-serif; width: 100%; height: 100%; overflow: hidden;
    display: flex; align-items: center; justify-content: center;
  }
  .wrap { position: relative; width: 100%; height: 100%; display: flex; align-items: center; justify-content: center; }
  video { width: 100%; height: 100%; object-fit: cover; transform: scaleX(-1); background: #000; }
  .guide {
    position: absolute; width: 68%; aspect-ratio: 3 / 4; max-height: 75%;
    border: 3px solid #14B8A6; border-radius: 50%;
    box-shadow: 0 0 0 9999px rgba(11, 25, 41, 0.35);
    pointer-events: none;
  }
</style>
<script src="$jsUrl" onerror="window.faceScriptFailed = true;"></script>
</head>
<body>
<div class="wrap">
  <video id="cam" autoplay muted playsinline></video>
  <div class="guide"></div>
</div>
<script>
  var MODE = '$modeStr';
  var MODEL_URL = '$modelUrl';
  var THRESHOLD = $threshold;
  var STORED = $storedJson;
  var streamRef = null;
  var modelsLoaded = false;

  window.stopCam = function() {
    try {
      if (streamRef) {
        streamRef.getTracks().forEach(function(t) { t.stop(); });
        streamRef = null;
      }
      var v = document.getElementById('cam');
      if (v) v.srcObject = null;
    } catch (e) {}
  };

  function sendStatus(m) {
    if (window.AndroidFace) window.AndroidFace.onStatus(m);
  }
  function sendReady(r) {
    if (window.AndroidFace) window.AndroidFace.onReady(r);
  }
  function sendBusy(b) {
    if (window.AndroidFace) window.AndroidFace.onBusy(b);
  }
  function sendError(m) {
    if (window.AndroidFace) window.AndroidFace.onError(m);
  }

  async function init() {
    try {
      sendStatus('Starting camera...');
      if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
        throw new Error('Camera supported illa indha WebView-la.');
      }
      var v = document.getElementById('cam');
      streamRef = await navigator.mediaDevices.getUserMedia({
        video: { facingMode: 'user', width: { ideal: 640 }, height: { ideal: 480 } },
        audio: false
      });
      v.srcObject = streamRef;
      await new Promise(function(resolve, reject) {
        v.onloadedmetadata = async function() {
          try { await v.play(); resolve(); } catch (e) { reject(e); }
        };
        v.onerror = function() { reject(new Error('Camera video failed.')); };
      });

      if (window.faceScriptFailed || !window.faceapi) {
        throw new Error('face-api.js load aagala. Internet connection check pannunga.');
      }

      sendStatus('Loading face models... (first time konjam neram aagum)');
      await Promise.all([
        faceapi.nets.tinyFaceDetector.loadFromUri(MODEL_URL),
        faceapi.nets.faceLandmark68Net.loadFromUri(MODEL_URL),
        faceapi.nets.faceRecognitionNet.loadFromUri(MODEL_URL)
      ]);
      modelsLoaded = true;
      sendReady(true);
      sendStatus(MODE === 'ENROLL'
        ? 'Ready! Mugham oval-kulla nalla velichathula vachi Capture button amuthunga.'
        : 'Ready! Verify button amuthunga.');
    } catch (err) {
      sendReady(false);
      sendError(err && err.message ? err.message : 'Camera/Model error.');
    }
  }

  async function captureOne() {
    var v = document.getElementById('cam');
    var opts = new faceapi.TinyFaceDetectorOptions({ inputSize: 320, scoreThreshold: 0.6 });
    var dets = await faceapi.detectAllFaces(v, opts).withFaceLandmarks().withFaceDescriptors();
    if (!dets || dets.length === 0) {
      throw new Error('Face detect aagala. Nalla light-la straight-a camera-va paarunga.');
    }
    if (dets.length > 1) {
      throw new Error('Multiple faces theriyudhu. Oru student mattum frame-la irunga.');
    }
    return dets[0].descriptor;
  }

  window.triggerFaceAction = async function() {
    if (!modelsLoaded) {
      sendError('Models innum load aagala. Konjam wait pannunga.');
      return;
    }
    sendBusy(true);
    try {
      if (MODE === 'ENROLL') {
        var samples = [];
        for (var i = 0; i < 3; i++) {
          sendStatus('Scanning face ' + (i + 1) + ' / 3...');
          var d = await captureOne();
          samples.push(d);
          if (i < 2) {
            await new Promise(function(res) { setTimeout(res, 250); });
          }
        }
        var avg = new Array(128).fill(0);
        for (var s = 0; s < samples.length; s++) {
          for (var j = 0; j < 128; j++) {
            avg[j] += Number(samples[s][j]);
          }
        }
        for (var k = 0; k < 128; k++) {
          avg[k] = Number((avg[k] / samples.length).toFixed(8));
        }
        window.stopCam();
        window.AndroidFace.onEnrollSuccess(JSON.stringify(avg));
      } else {
        if (!Array.isArray(STORED) || STORED.length !== 128) {
          throw new Error('Profile-la valid 128D face descriptor illa.');
        }
        sendStatus('Verifying face...');
        var live = await captureOne();
        var storedFloat = new Float32Array(STORED);
        var dist = Number(faceapi.euclideanDistance(live, storedFloat).toFixed(4));
        if (dist >= THRESHOLD) {
          throw new Error('Face match aagala (distance ' + dist + ' >= ' + THRESHOLD + '). Thirumba try pannunga.');
        }
        window.stopCam();
        window.AndroidFace.onVerifySuccess(dist);
      }
    } catch (err) {
      sendError(err && err.message ? err.message : 'Face scan failed.');
    }
  };

  init();
</script>
</body>
</html>
""".trimIndent()
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun FaceScannerDialog(
    mode: FaceScanMode,
    storedDescriptor: List<Double>? = null,
    onDismiss: () -> Unit,
    onEnrolled: (List<Double>) -> Unit = {},
    onVerified: (Double) -> Unit = {}
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var statusText by remember { mutableStateOf("Camera permission check pannudhu...") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var isReady by remember { mutableStateOf(false) }
    var isBusy by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            errorText = "Face scan panna Camera permission thevai. Allow button click pannunga."
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.let { wv ->
                wv.evaluateJavascript("window.stopCam && window.stopCam()", null)
                wv.stopLoading()
                wv.destroy()
            }
            webViewRef = null
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF0B1929)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = if (mode == FaceScanMode.ENROLL) "Face Biometric Enroll (128D)" else "Face Verification",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "face-api.js v0.22.2 · threshold < ${SupabaseConfig.FACE_MATCH_THRESHOLD}",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    if (hasCameraPermission) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.mediaPlaybackRequiresUserGesture = false
                                    settings.allowFileAccess = false
                                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                    webViewClient = WebViewClient()
                                    webChromeClient = object : WebChromeClient() {
                                        override fun onPermissionRequest(request: PermissionRequest?) {
                                            if (request == null) return
                                            val wantsCamera = request.resources.contains(
                                                PermissionRequest.RESOURCE_VIDEO_CAPTURE
                                            )
                                            if (wantsCamera) {
                                                request.grant(arrayOf(PermissionRequest.RESOURCE_VIDEO_CAPTURE))
                                            } else {
                                                request.deny()
                                            }
                                        }
                                    }
                                    addJavascriptInterface(
                                        FaceJsBridge(
                                            onStatusChange = {
                                                statusText = it
                                                errorText = null
                                            },
                                            onReadyChange = { isReady = it },
                                            onBusyChange = { isBusy = it },
                                            onEnrollResult = { desc ->
                                                onEnrolled(desc)
                                            },
                                            onVerifyResult = { dist ->
                                                onVerified(dist)
                                            },
                                            onErrorMessage = { err ->
                                                errorText = err
                                            }
                                        ),
                                        "AndroidFace"
                                    )
                                    loadDataWithBaseURL(
                                        "https://gasc.local/",
                                        buildFaceScannerHtml(mode, storedDescriptor),
                                        "text/html",
                                        "UTF-8",
                                        null
                                    )
                                    webViewRef = this
                                }
                            }
                        )
                    } else {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = Color(0xFF14B8A6),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "Camera permission allow pannunga face scan panna.",
                                color = Color.White,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { permLauncher.launch(Manifest.permission.CAMERA) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488))
                            ) {
                                Text("Allow Camera")
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0F2942))
                        .padding(16.dp)
                ) {
                    if (!errorText.isNullOrBlank()) {
                        Surface(
                            color = Color(0xFF7F1D1D),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                        ) {
                            Text(
                                text = errorText ?: "",
                                color = Color(0xFFFECACA),
                                fontSize = 13.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    } else {
                        Text(
                            text = statusText,
                            color = Color(0xFFE2E8F0),
                            fontSize = 13.sp,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel", color = Color.White)
                        }
                        Button(
                            onClick = {
                                errorText = null
                                webViewRef?.evaluateJavascript(
                                    "window.triggerFaceAction && window.triggerFaceAction();",
                                    null
                                )
                            },
                            enabled = isReady && !isBusy && hasCameraPermission,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
                            modifier = Modifier.weight(2f)
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    if (mode == FaceScanMode.ENROLL) "Capture Face (3x)"
                                    else "Verify & Mark PRESENT",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    if (!isReady && hasCameraPermission && errorText == null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Face models loading...",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }
            }
        }
    }
}
