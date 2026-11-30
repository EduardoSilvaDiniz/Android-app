package com.hardware.scanner.app.view.screen

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

@OptIn(ExperimentalGetImage::class)
@Composable
fun CameraScreen(
  onBackScreen: () -> Unit,
  viewModel: CameraViewModel = hiltViewModel()
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  var waitIndefinitely by remember { mutableStateOf(false) }
  var isTorchOn by remember { mutableStateOf(false) }
  var camera by remember { mutableStateOf<Camera?>(null) }
  var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
  var hasCameraPermission by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED
    )
  }
  var permissionDenied by remember { mutableStateOf(false) }

  val permissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission()
  ) { granted ->
    hasCameraPermission = granted
    permissionDenied = !granted
  }

  val barcodeScanner = remember {
    val options = BarcodeScannerOptions.Builder()
      .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
      .build()
    BarcodeScanning.getClient(options)
  }
  val imageAnalysis = remember {
    ImageAnalysis.Builder()
      .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
      .build()
  }
  val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
  val currentCameraProvider = rememberUpdatedState(cameraProvider)
  val onQrCodeDetected = rememberUpdatedState(newValue = { value: String ->
    viewModel.sendQrCode(value, waitIndefinitely)
  })

  LaunchedEffect(Unit) {
    if (!hasCameraPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
  }
  LaunchedEffect(permissionDenied) {
    if (permissionDenied) {
      snackbarHostState.showSnackbar("A permissão da câmera é necessária para ler QR Codes.")
    }
  }
  DisposableEffect(imageAnalysis, cameraExecutor, barcodeScanner) {
    onDispose {
      imageAnalysis.clearAnalyzer()
      currentCameraProvider.value?.unbindAll()
      cameraExecutor.shutdown()
      barcodeScanner.close()
    }
  }

  Scaffold(
    snackbarHost = { SnackbarHost(snackbarHostState) },
    containerColor = Color.Black
  ) { padding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
    ) {
      if (hasCameraPermission) {
        AndroidView(
          modifier = Modifier.fillMaxSize(),
          factory = { viewContext ->
            val previewView = PreviewView(viewContext)
            imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
              val mediaImage = imageProxy.image
              if (mediaImage == null) {
                imageProxy.close()
              } else {
                val image = InputImage.fromMediaImage(
                  mediaImage,
                  imageProxy.imageInfo.rotationDegrees
                )
                barcodeScanner.process(image)
                  .addOnSuccessListener { barcodes ->
                    barcodes.firstNotNullOfOrNull { it.rawValue?.takeIf(String::isNotBlank) }
                      ?.let { onQrCodeDetected.value(it) }
                  }
                  .addOnCompleteListener { imageProxy.close() }
              }
            }

            val cameraProviderFuture = ProcessCameraProvider.getInstance(viewContext)
            cameraProviderFuture.addListener({
              val provider = cameraProviderFuture.get()
              cameraProvider = provider
              val preview = Preview.Builder().build().also {
                it.surfaceProvider = previewView.surfaceProvider
              }
              provider.unbindAll()
              camera = provider.bindToLifecycle(
                lifecycleOwner,
                CameraSelector.DEFAULT_BACK_CAMERA,
                preview,
                imageAnalysis
              )
            }, ContextCompat.getMainExecutor(viewContext))
            previewView
          }
        )
      } else {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
          contentAlignment = Alignment.Center
        ) {
          Text("Permissão da câmera necessária", color = Color.White)
        }
      }

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 20.dp),
        contentAlignment = Alignment.TopCenter
      ) {
        Text(
          text = "Aponte para o QR Code da nota fiscal",
          color = Color.White,
          fontSize = 13.sp,
          fontWeight = FontWeight.Medium,
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.Black.copy(alpha = 0.7f))
            .padding(horizontal = 16.dp, vertical = 10.dp)
        )
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .align(Alignment.BottomCenter)
          .background(Color.Black.copy(alpha = 0.9f))
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        if (uiState.isSending || uiState.response != null || uiState.error != null) {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF202124))
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 220.dp)
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              if (uiState.isSending) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                  )
                  Spacer(Modifier.width(10.dp))
                  Text(
                    if (waitIndefinitely) "Aguardando o n8n sem limite de tempo..."
                    else "Aguardando o n8n (até 30 segundos)...",
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                  )
                }
              } else {
                Text(
                  if (uiState.error == null) "Resposta do n8n" else "Falha na consulta",
                  color = if (uiState.error == null) Color(0xFF9FE3B0) else Color(0xFFFFB4AB),
                  fontWeight = FontWeight.Bold
                )
                Text(
                  text = uiState.error ?: uiState.response.orEmpty(),
                  color = Color.White,
                  fontSize = 13.sp
                )
                Button(onClick = viewModel::scanAnotherCode) {
                  Text("Escanear outro QR Code")
                }
              }
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(
            onClick = {
              isTorchOn = !isTorchOn
              camera?.cameraControl?.enableTorch(isTorchOn)
            },
            enabled = camera?.cameraInfo?.hasFlashUnit() == true
          ) {
            Icon(
              imageVector = if (isTorchOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
              contentDescription = "Alternar lanterna",
              tint = Color.White
            )
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Column {
              Text("Aguardar sem limite", color = Color.White, fontSize = 13.sp)
              Text("Modo de testes", color = Color.LightGray, fontSize = 11.sp)
            }
            Switch(
              checked = waitIndefinitely,
              onCheckedChange = { waitIndefinitely = it },
              enabled = !uiState.isSending
            )
          }

          IconButton(onClick = onBackScreen) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Voltar",
              tint = Color.White
            )
          }
        }
      }
    }
  }
}
