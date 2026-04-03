package com.banti.studyplanner
import com.banti.studyplanner.receiver.ReminderReceiver



import android.app.*
import android.content.*
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.banti.studyplanner.data.*

import kotlinx.coroutines.*
import java.util.*

class MainActivity : AppCompatActivity() {
    lateinit var progressBar: ProgressBar
    lateinit var tvProgress: TextView

    private lateinit var db: TaskDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = TaskDatabase.getDatabase(this)
        progressBar = findViewById(R.id.progressBar)
        tvProgress = findViewById(R.id.tvProgress)

        val etSubject = findViewById<EditText>(R.id.etSubject)
        val etTask = findViewById<EditText>(R.id.etTask)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            val window = window
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            window.statusBarColor = resources.getColor(R.color.white)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        }



        recyclerView.layoutManager = LinearLayoutManager(this)

        btnSave.setOnClickListener {

            val subject = etSubject.text.toString().trim()
            val task = etTask.text.toString().trim()

            if (subject.isEmpty() || task.isEmpty()) {
                Toast.makeText(this, "Subject aur Task dono fill karo", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            CoroutineScope(Dispatchers.IO).launch {
                db.taskDao().insertTask(
                    TaskEntity(subject = subject, task = task)
                )
                loadData(recyclerView)
            }

            etSubject.text.clear()
            etTask.text.clear()

            Toast.makeText(this, "Task Saved", Toast.LENGTH_SHORT).show()
        }

        setReminder()
        loadData(recyclerView)

    }

    private fun loadData(rv: RecyclerView) {
        CoroutineScope(Dispatchers.IO).launch {
            val list = db.taskDao().getAllTasks()
            withContext(Dispatchers.Main) {

                rv.adapter = TaskAdapter(
                    list,
                    onChecked = {
                        CoroutineScope(Dispatchers.IO).launch {
                            db.taskDao().updateTask(it)
                            updateProgress()
                            loadData(rv)
                        }
                    },
                    onLongClick = { task ->
                        showDeleteDialog(task, rv)
                    }
                )

                updateProgress()
            }
        }
    }



    private fun setReminder() {
        val alarmManager = getSystemService(ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 8)

        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent

        )
    }
    private fun updateProgress() {
        CoroutineScope(Dispatchers.IO).launch {
            val total = db.taskDao().totalTasks()
            val done = db.taskDao().completedTasks()

            val percent = if (total == 0) 0 else (done * 100 / total)

            withContext(Dispatchers.Main) {
                progressBar.progress = percent
                tvProgress.text = "Progress: $percent%"
            }

            // Notification sirf tab trigger ho jab tasks ho aur 100% complete ho
            if (total > 0 && percent == 100) {
                showCompletionNotification()
            }
        }
    }
    private fun showCompletionNotification() {
        val manager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channelId = "complete_channel"

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Task Complete",
                NotificationManager.IMPORTANCE_HIGH
            )
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("🎉 Congratulations")
            .setContentText("All tasks completed! Great job 👏")
            .setAutoCancel(true)
            .build()

        manager.notify(100, notification)
    }
    private fun showDeleteDialog(task: TaskEntity, rv: RecyclerView) {
        AlertDialog.Builder(this)
            .setTitle("Delete Task")
            .setMessage("Do you want to delete this task?")
            .setPositiveButton("Delete") { _, _ ->
                CoroutineScope(Dispatchers.IO).launch {
                    db.taskDao().deleteTask(task)

                    // Delete ke baad data reload aur progress update
                    withContext(Dispatchers.Main) {
                        loadData(rv)
                        updateProgress()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    override fun onBackPressed() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Warning!")
            .setMessage("Are you sure you want to exit ? ")
            .setIcon(android.R.drawable.ic_dialog_alert)
            .setCancelable(false)
            .setPositiveButton("Yes") { _, _ ->
                finish()   // App बंद होगा
            }
            .setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()  // Alert box बंद
            }
            .show()
    }

}
