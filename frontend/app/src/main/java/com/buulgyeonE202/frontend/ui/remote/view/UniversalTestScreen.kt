package com.buulgyeonE202.frontend.ui.remote.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.buulgyeonE202.frontend.ui.remote.viewmodel.UniversalControlViewModel

@Composable
fun UniversalTestScreen(
    viewModel: UniversalControlViewModel = hiltViewModel()
) {
    // 화면 켜지면 두 기기 연결 시도
    LaunchedEffect(Unit) {
        viewModel.connectAll()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🚀 통합 제어 센터", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(30.dp))

        // 섹션 1: PC 제어
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("💻 PC (Windows)", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { viewModel.pcNextSlide() }, modifier = Modifier.fillMaxWidth()) {
                    Text("PPT 다음 장 (Right Arrow)")
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 섹션 2: Pi 제어
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("🍓 Raspberry Pi (Gimbal)", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { viewModel.gimbalCenter() }, modifier = Modifier.fillMaxWidth()) {
                    Text("짐벌 정면 보기 (0.5, 0.5)")
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 섹션 3: 동시 제어
        Button(
            onClick = { viewModel.startPresentation() },
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
            modifier = Modifier.fillMaxWidth().height(60.dp)
        ) {
            Text("🔥 동시 실행 (PPT 넘기기 + 짐벌 이동)")
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 섹션 4: 동시 제어
        Button(
            onClick = { viewModel.startPptFromBeginning() },
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
            modifier = Modifier.fillMaxWidth().height(60.dp)
        ) {
            Text("발표 처음부터 시작 (Shift + F5)")
        }
    }
}