package com.example.mnimath

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Vibrator
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import kotlin.math.sqrt
import kotlin.random.Random

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var questionText: TextView
    private lateinit var answerInput: EditText
    private lateinit var scoreText: TextView
    private lateinit var studentInfo: TextView

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var lastShakeTime = 0L

    private lateinit var sharedPref: SharedPreferences

    private var num1 = 0
    private var num2 = 0
    private var score = 0
    private var highScore = 0
    private var correctAnswer = 0

    // 🔊 เสียง (ใช้เฉพาะตอนกด Check)
    private var correctSound: MediaPlayer? = null
    private var wrongSound: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        questionText = findViewById(R.id.questionText)
        answerInput = findViewById(R.id.answerInput)
        scoreText = findViewById(R.id.scoreText)
        studentInfo = findViewById(R.id.studentInfo)

        studentInfo.text = "6704101345 - บุญนุชัย บุญเต็ม"

        sharedPref = getSharedPreferences("MATH_PREF", MODE_PRIVATE)
        highScore = sharedPref.getInt("HIGH_SCORE", 0)

        updateScore()

        // Sensor
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        // 🔊 โหลดเสียง (ใช้เฉพาะตอนกด Check)
        correctSound = MediaPlayer.create(this, R.raw.correct)
        wrongSound = MediaPlayer.create(this, R.raw.wrong)

        generateQuestion()

        findViewById<Button>(R.id.checkButton).setOnClickListener {
            checkAnswer()
        }

        findViewById<Button>(R.id.resetButton).setOnClickListener {
            resetGame()
        }

        findViewById<Button>(R.id.exitButton).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.langButton).setOnClickListener {
            val current = AppCompatDelegate.getApplicationLocales().toLanguageTags()
            val newLang = if (current.contains("th")) "en" else "th"
            val appLocale = LocaleListCompat.forLanguageTags(newLang)
            AppCompatDelegate.setApplicationLocales(appLocale)
        }
    }

    // ==============================
    // สุ่มคำถาม
    // ==============================
    private fun generateQuestion() {

        num1 = Random.nextInt(1, 20)
        num2 = Random.nextInt(1, 20)

        when (Random.nextInt(1, 4)) {
            1 -> {
                correctAnswer = num1 + num2
                questionText.text = "$num1 + $num2 = ?"
            }
            2 -> {
                correctAnswer = num1 - num2
                questionText.text = "$num1 - $num2 = ?"
            }
            3 -> {
                correctAnswer = num1 * num2
                questionText.text = "$num1 × $num2 = ?"
            }
        }
    }

    // ==============================
    // ตรวจคำตอบ (มีเสียงเฉพาะตรงนี้)
    // ==============================
    private fun checkAnswer() {

        val userAnswer = answerInput.text.toString().toIntOrNull()

        if (userAnswer == null) {
            Toast.makeText(this, "กรุณาใส่คำตอบ", Toast.LENGTH_SHORT).show()
            return
        }

        val isCorrect = userAnswer == correctAnswer

        if (isCorrect) {
            score++
            correctSound?.start()
        } else {
            wrongSound?.start()
        }

        if (score > highScore) {
            highScore = score
            sharedPref.edit().putInt("HIGH_SCORE", highScore).apply()
        }

        updateScore()

        val intent = Intent(this, ResultActivity::class.java)
        intent.putExtra("IS_CORRECT", isCorrect)
        intent.putExtra("SCORE", score)
        intent.putExtra("HIGH_SCORE", highScore)
        startActivity(intent)

        answerInput.text.clear()
        generateQuestion()
    }

    // ==============================
    // รีเซตเกม (ไม่มีเสียง)
    // ==============================
    private fun resetGame() {
        score = 0
        updateScore()
        answerInput.text.clear()
        generateQuestion()
    }

    private fun updateScore() {
        scoreText.text = getString(R.string.score_format, score, highScore)
    }

    // ==============================
    // เขย่าเครื่อง (ไม่มีเสียง)
    // ==============================
    override fun onSensorChanged(event: SensorEvent?) {
        if (event != null) {

            val acceleration = sqrt(
                (event.values[0] * event.values[0] +
                        event.values[1] * event.values[1] +
                        event.values[2] * event.values[2]).toDouble()
            )

            val currentTime = System.currentTimeMillis()

            if (acceleration > 20) {
                if (currentTime - lastShakeTime > 1000) {
                    lastShakeTime = currentTime
                    resetGame()

                    val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                    vibrator.vibrate(200)
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onResume() {
        super.onResume()
        accelerometer?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onDestroy() {
        super.onDestroy()
        correctSound?.release()
        wrongSound?.release()
        correctSound = null
        wrongSound = null
    }
}
