package com.example.account

import Mchezo
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class ViewMchezoActivity : AppCompatActivity() {

    private val TAG = "ViewMchezoActivity"
    private lateinit var recyclerViewMchezo: RecyclerView
    private lateinit var adapter: MchezoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_mchezo)

        // Initialize UI elements
        val backButton = findViewById<ImageView>(R.id.backButton)
        backButton.setOnClickListener { onBackPressed() }

        Log.d(TAG, "onCreate called")

        // Get user ID from intent
        val userId = intent.getStringExtra("userId")
        Log.d(TAG, "User ID: $userId")

        // Initialize Firestore instance
        val db = FirebaseFirestore.getInstance()

        // Initialize UI elements
        val textViewNoMchezo = findViewById<TextView>(R.id.textViewNoMchezo)
        recyclerViewMchezo = findViewById(R.id.recyclerViewMchezo)
        recyclerViewMchezo.layoutManager = LinearLayoutManager(this)

        if (userId != null) {
            // Retrieve Mchezo data for the specific user with status "started"
            db.collection("mchezoCollection")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener { querySnapshot ->
                    val mchezos = querySnapshot.documents.mapNotNull { document ->
                        document.toObject(Mchezo::class.java)?.apply { id = document.id }
                    }

                    if (mchezos.isNotEmpty()) {
                        adapter = MchezoAdapter(mchezos) { mchezoId ->
                            Log.d(TAG, "Clicked Mchezo ID: $mchezoId")
                            val intent = Intent(this, MchezoDetailsActivity::class.java)
                            intent.putExtra("mchezoId", mchezoId)
                            startActivity(intent)
                        }
                        recyclerViewMchezo.adapter = adapter
                        recyclerViewMchezo.visibility = View.VISIBLE
                        textViewNoMchezo.visibility = View.GONE
                    } else {
                        textViewNoMchezo.visibility = View.VISIBLE
                        recyclerViewMchezo.visibility = View.GONE
                    }
                }
                .addOnFailureListener { exception ->
                    Log.e(TAG, "Error getting Mchezo data", exception)
                    textViewNoMchezo.visibility = View.VISIBLE
                    recyclerViewMchezo.visibility = View.GONE
                }
        } else {
            Log.e(TAG, "User ID is null")
        }
    }
}
