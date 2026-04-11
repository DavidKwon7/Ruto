package com.handylab.ruto

import android.app.Application
import androidx.work.Configuration
import com.handylab.ruto.util.NotificationUtil
import com.handylab.ruto.workManager.AppWorkerFactory
import com.kakao.sdk.common.KakaoSdk
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class MyApp : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: AppWorkerFactory

    override fun onCreate() {
        super.onCreate()
        KakaoSdk.init(this, BuildConfig.KAKAO_NATIVE_APP_KEY)
        NotificationUtil.ensureChannel(this)
        androidx.work.WorkManager.initialize(this, workManagerConfiguration)
    }

    override val workManagerConfiguration: Configuration get() =
        Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}