package com.mobilelegend.wlo

import android.Manifest
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.rememberNavController
import com.mobilelegend.wlo.core.network.PingTester
import com.mobilelegend.wlo.core.permissions.PermissionHelper
import com.mobilelegend.wlo.data.repository_impl.WifiRepositoryImpl
import com.mobilelegend.wlo.data.repository_impl.WloWebService
import com.mobilelegend.wlo.data.sensor.WifiScanner
import com.mobilelegend.wlo.domain.usecase.CalculateScoreUseCase
import com.mobilelegend.wlo.domain.usecase.PerformBenchmarkUseCase
import com.mobilelegend.wlo.domain.usecase.StreamLiveWifiUseCase
import com.mobilelegend.wlo.presentation.live_radar.LiveRadarViewModel
import com.mobilelegend.wlo.presentation.measure_and_result.MeasureViewModel
import com.mobilelegend.wlo.presentation.navigation.AppNavigation
import com.mobilelegend.wlo.presentation.theme.AppBackground
import com.mobilelegend.wlo.presentation.theme.WloTheme

class MainActivity : ComponentActivity() {

    private lateinit var permissionHelper: PermissionHelper
    private lateinit var liveRadarViewModel: LiveRadarViewModel
    private lateinit var measureViewModel: MeasureViewModel

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        liveRadarViewModel.refreshHardwareStatus()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ADDED: Bật Edge-to-Edge chuẩn Android 15 (API 35) với thanh trạng thái & điều hướng sáng
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE)
        )

        // 1. Khởi tạo Core & Hardware
        permissionHelper = PermissionHelper(applicationContext)
        val wifiScanner = WifiScanner(applicationContext)
        val pingTester = PingTester()
        val wifiRepository = WifiRepositoryImpl(wifiScanner, pingTester, permissionHelper, applicationContext)
        val webService = WloWebService(applicationContext, BuildConfig.WLO_BACKEND_URL)

        // 2. Khởi tạo UseCases
        val streamLiveWifiUseCase = StreamLiveWifiUseCase(wifiRepository)
        val calculateScoreUseCase = CalculateScoreUseCase()
        val performBenchmarkUseCase = PerformBenchmarkUseCase(wifiRepository, calculateScoreUseCase)

        // 3. Khởi tạo ViewModels
        val viewModels = ViewModelProvider(this, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = when (modelClass) {
                LiveRadarViewModel::class.java -> LiveRadarViewModel(streamLiveWifiUseCase, wifiRepository) as T
                MeasureViewModel::class.java -> MeasureViewModel(performBenchmarkUseCase, webService::record) as T
                else -> error("Unknown ViewModel: $modelClass")
            }
        })
        liveRadarViewModel = viewModels[LiveRadarViewModel::class.java]
        measureViewModel = viewModels[MeasureViewModel::class.java]

        // 4. Yêu cầu cấp quyền khi mở ứng dụng lần đầu
        requestRequiredPermissions()

        setContent {
            WloTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = AppBackground
                ) {
                    val navController = rememberNavController()
                    AppNavigation(
                        navController = navController,
                        liveRadarViewModel = liveRadarViewModel,
                        measureViewModel = measureViewModel,
                        webService = webService,
                        onOpenLocationSettings = {
                            startActivity(permissionHelper.createLocationSettingsIntent())
                        },
                        onOpenAppSettings = {
                            startActivity(permissionHelper.createAppSettingsIntent())
                        },
                        onOpenWifiSettings = {
                            startActivity(permissionHelper.createWifiSettingsIntent())
                        }
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        liveRadarViewModel.setForeground(true)
    }

    override fun onResume() {
        super.onResume()
        liveRadarViewModel.refreshHardwareStatus()
    }

    override fun onStop() {
        if (::liveRadarViewModel.isInitialized) liveRadarViewModel.setForeground(false)
        // A foreground-only measurement must not continue after leaving the activity.
        if (::measureViewModel.isInitialized) measureViewModel.cancelBenchmark()
        super.onStop()
    }

    private fun requestRequiredPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        permissionLauncher.launch(permissions.toTypedArray())
    }
}
