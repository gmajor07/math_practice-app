package com.example.account

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class GameProgressActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_progress)

        val recyclerView: RecyclerView = findViewById(R.id.recyclerViewProgress)
        val gameId = intent.getStringExtra("mchezoId") ?: return

        recyclerView.layoutManager = LinearLayoutManager(this)

        fetchGameProgress(gameId) { users ->
            recyclerView.adapter = UsersProgressAdapter(users)
        }
    }

    private fun fetchGameProgress(mchezoId: String, callback: (List<User>) -> Unit) {
        val db = FirebaseFirestore.getInstance()
        val gameRef = db.collection("mchezoCollection").document(mchezoId)

        gameRef.get().addOnSuccessListener { document ->
            val group = document.getString("group") ?: return@addOnSuccessListener

            val usersRef = db.collection("users")
                .whereEqualTo("group", group)
                .whereEqualTo("status", 1)

            usersRef.get().addOnSuccessListener { querySnapshot ->
                val users = querySnapshot.documents.mapNotNull { it.toObject(User::class.java) }
                callback(users)
            }.addOnFailureListener { e ->
                Log.e("GameProgressActivity", "Failed to retrieve users: ${e.message}", e)
            }
        }.addOnFailureListener { e ->
            Log.e("GameProgressActivity", "Failed to retrieve game: ${e.message}", e)
        }
    }
}
