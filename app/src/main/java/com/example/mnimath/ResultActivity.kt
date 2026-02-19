package com.example.mnimath

import android.os.Bundle
import android.widget.TextView
import com.google.android.material.button.MaterialButton
import androidx.appcompat.app.AppCompatActivity

class ResultActivity : AppCompatActivity() {

    private lateinit var resultText: TextView
    private lateinit var highScoreText: TextView
    private lateinit var backButton: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        // bind view (ต้องตรงกับ XML เท่านั้น)
        resultText = findViewById(R.id.resultText)
        highScoreText = findViewById(R.id.highScoreText)
        backButton = findViewById(R.id.backButton)

        // รับค่าจาก MainActivity
        val isCorrect = intent.getBooleanExtra("IS_CORRECT", false)
        val score = intent.getIntExtra("SCORE", 0)
        val highScore = intent.getIntExtra("HIGH_SCORE", 0)

        // แสดงผล
        if (isCorrect) {
            resultText.text = getString(R.string.correct)
        } else {
            resultText.text = getString(R.string.wrong)
        }

        // ตอนนี้แสดงเฉพาะ High Score (เพราะ XML ไม่มี scoreText)
        highScoreText.text = "Score: $score\nHigh Score: $highScore"

        backButton.setOnClickListener {
            finish()
        }
    }
}
