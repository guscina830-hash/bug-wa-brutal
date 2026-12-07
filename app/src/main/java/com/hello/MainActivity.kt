package com.hello

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(TextView(this).apply {
            text = "Hello APK 👋\nBuild via GitHub Actions dari HP!"
            textSize = 20f
            setPadding(50, 50, 50, 50)
        })
    }
}
