package ucb.edu.bo.di

import android.content.Context
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger

/** Se llama desde MainApplication.onCreate(). */
fun initKoinAndroid(context: Context) {
    initKoin {
        androidLogger()
        androidContext(context)
    }
}
