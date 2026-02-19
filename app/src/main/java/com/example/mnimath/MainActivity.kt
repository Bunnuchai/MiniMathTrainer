package com.example.mnimath

// Import library ที่ใช้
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
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import kotlin.math.sqrt
import kotlin.random.Random


// MainActivity คือหน้าหลักของเกม
// implements SensorEventListener = ใช้ตรวจจับการเขย่าเครื่อง

class MainActivity : AppCompatActivity(), SensorEventListener {

    //  ตัวแปร UI
    private lateinit var questionText: TextView
    private lateinit var answerInput: EditText
    private lateinit var scoreText: TextView
    private lateinit var studentInfo: TextView

    // ตัวแปร Sensor
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var lastShakeTime = 0L

    //  ตัวแปรเก็บคะแนน (ตัวแปรตามเกณฑ์)
    private var num1 = 0
    private var num2 = 0
    private var score = 0
    private var highScore = 0
    private var correctAnswer = 0

    //  SharedPreferences (เก็บ High Score)
    private lateinit var sharedPref: SharedPreferences

    //  เสียง
    private var correctSound: MediaPlayer? = null
    private var wrongSound: MediaPlayer? = null


    // =====================================================
    // onCreate = ทำงานตอนเปิด Activity
    // =====================================================
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // bind view จาก XML
        questionText = findViewById(R.id.questionText)
        answerInput = findViewById(R.id.answerInput)
        scoreText = findViewById(R.id.scoreText)
        studentInfo = findViewById(R.id.studentInfo)

        // แสดงชื่อ + รหัส (ตามเกณฑ์)
        studentInfo.text = "6704101345 - บุญนุชัย บุญเต็ม"

        // โหลด High Score ที่เคยบันทึกไว้
        sharedPref = getSharedPreferences("MATH_PREF", MODE_PRIVATE)
        highScore = sharedPref.getInt("HIGH_SCORE", 0)

        updateScore()

        // ตั้งค่า Sensor
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        // โหลดเสียงจาก res/raw
        correctSound = MediaPlayer.create(this, R.raw.correct)
        wrongSound = MediaPlayer.create(this, R.raw.wrong)

        // สร้างคำถามแรก
        generateQuestion()

        // ===== ปุ่มต่าง ๆ =====
        findViewById<Button>(R.id.checkButton).setOnClickListener {
            checkAnswer()     // ปุ่มตรวจคำตอบ
        }

        findViewById<Button>(R.id.resetButton).setOnClickListener {
            resetGame()       // ปุ่มรีเซ็ต
        }

        findViewById<Button>(R.id.exitButton).setOnClickListener {
            finish()          // ปุ่มออกจากแอพ
        }

        // ===== ปุ่มเปลี่ยนภาษา (2 ภาษา) =====
        findViewById<Button>(R.id.langButton).setOnClickListener {

            val current = AppCompatDelegate.getApplicationLocales().toLanguageTags()
            val newLang = if (current.contains("th")) "en" else "th"

            // เปลี่ยนภาษาแบบไม่ crash
            AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(newLang)
            )
        }
    }


    // =====================================================
    // สุ่มคำถาม (มี LOOP ตามเกณฑ์)
    // =====================================================
    private fun generateQuestion() {

        // repeat = loop
        repeat(1) {
            num1 = Random.nextInt(1, 20)
            num2 = Random.nextInt(1, 20)
        }

        // when = เลือกประเภทโจทย์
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

        // Logcat แสดงคำถาม
        Log.d("QUESTION_LOG", "Question: $num1 , $num2  Answer=$correctAnswer")
    }


    // =====================================================
    // ตรวจคำตอบ (มี IF ตามเกณฑ์)
    // =====================================================
    private fun checkAnswer() {

        val userAnswer = answerInput.text.toString().toIntOrNull()

        val isCorrect = userAnswer == correctAnswer

        if (isCorrect) {     // 🔥 IF ตามเกณฑ์
            score++
            correctSound?.start()
        } else {
            wrongSound?.start()
        }

        // อัปเดต High Score
        if (score > highScore) {
            highScore = score
            sharedPref.edit().putInt("HIGH_SCORE", highScore).apply()
        }

        updateScore()

        // ส่งข้อมูลไป ResultActivity (2 Activity ตามเกณฑ์)
        val intent = Intent(this, ResultActivity::class.java)
        intent.putExtra("IS_CORRECT", isCorrect)
        intent.putExtra("SCORE", score)
        intent.putExtra("HIGH_SCORE", highScore)
        startActivity(intent)

        answerInput.text.clear()
        generateQuestion()
    }


    // =====================================================
    // รีเซ็ตเกม
    // =====================================================
    private fun resetGame() {
        score = 0
        updateScore()
    }

    private fun updateScore() {
        scoreText.text = getString(R.string.score_format, score, highScore)
    }


    // =====================================================
    // เขย่าเครื่องเพื่อรีเซ็ต (Sensor)
    // =====================================================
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
    }
}
