package com.example.lab_3_lifecycle_s75181

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle

class CounterViewModel(
    private val state: SavedStateHandle
) : ViewModel() {

    var count: Int
        get() = state["count"] ?: 0
        set(value) {
            state["count"] = value
        }

    init {
        Log.d("LC_VM", "ViewModel created")
    }

    override fun onCleared() {
        Log.d("LC_VM", "ViewModel destroyed")
    }
}

class MainActivity : LoggingActivity() {
    private val vm: CounterViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycle.addObserver(LogObserver())
        Log.d(
            "LC_PREF",
            "saved=${getSharedPreferences("lab", MODE_PRIVATE).getInt("saved", -1)}"
        )
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val tvCount = findViewById<TextView>(R.id.tvCount)
        tvCount.text = "Count: ${vm.count}"
        val btnOnPlus = findViewById<Button>(R.id.btnOnPlus)
        val btnOnDialog = findViewById<Button>(R.id.btnOnDialog)
        val btnOnSecond = findViewById<Button>(R.id.btnOnSecond)
        val btnOnTransparent = findViewById<Button>(R.id.btnOnTransparent)
        val btnOnFinish = findViewById<Button>(R.id.btnOnFinish)

        btnOnPlus.setOnClickListener {
            vm.count++
            tvCount.text = "Count: ${vm.count}"
        }

        btnOnDialog.setOnClickListener {
            AlertDialog.Builder(this).setTitle("Dialog")
                .setMessage("See Logcat Area").setPositiveButton("OK", null).show()
        }

        btnOnSecond.setOnClickListener {
            val intent = Intent(this, Second_Activity::class.java)
            startActivity(intent)
        }

        btnOnTransparent.setOnClickListener {
            val intent = Intent(this, Transparent_Activity::class.java)
            startActivity(intent)
        }

        btnOnFinish.setOnClickListener {
            finish()
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                ticker().collect {
                    Log.d("LC_FLOW", "tick $it")
                }
            }
        }
    }

    private fun ticker() = flow {
        var i = 0
        while (true) {
            emit(i++)
            delay(1000)
        }
    }

    override fun onStop() {
        super.onStop()
        getSharedPreferences("lab", MODE_PRIVATE)
            .edit()
            .putInt("saved", vm.count)
            .apply()
    }
}