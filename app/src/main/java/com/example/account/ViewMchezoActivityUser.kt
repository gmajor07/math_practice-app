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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ViewMchezoActivityUser : AppCompatActivity() {

    private val TAG = "ViewMchezoActivityUser"
    private lateinit var recyclerViewMchezo: RecyclerView
    private lateinit var adapter: MchezoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_mchezo_user)

        // Initialize UI elements
        val backButton = findViewById<ImageView>(R.id.backButton)
        backButton.setOnClickListener { onBackPressed() }

        Log.d(TAG, "onCreate called")

        // Initialize Firestore instance
        val db = FirebaseFirestore.getInstance()

        // Initialize UI elements
        val textViewNoMchezo = findViewById<TextView>(R.id.textViewNoMchezo)
        recyclerViewMchezo = findViewById(R.id.recyclerViewMchezo)
        recyclerViewMchezo.layoutManager = LinearLayoutManager(this)

        // Get current user and retrieve their group
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId != null) {
            // Fetch user group from Firestore
            db.collection("users").document(userId).get()
                .addOnSuccessListener { userDocument ->
                    val userGroup = userDocument.getString("group")

                    if (userGroup != null) {
                        // Retrieve Mchezo data for the specific group
                        db.collection("mchezoCollection")
                            .whereEqualTo("group", userGroup)
                            .get()
                            .addOnSuccessListener { querySnapshot ->
                                val mchezos = querySnapshot.documents.mapNotNull { document ->
                                    document.toObject(Mchezo::class.java)?.apply { id = document.id }
                                }

                                if (mchezos.isNotEmpty()) {
                                    adapter = MchezoAdapter(mchezos) { mchezoId ->
                                        val intent = Intent(this, MchezoDetailsActivityUser::class.java)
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
                        Log.e(TAG, "com.example.account.User group is null")
                        textViewNoMchezo.visibility = View.VISIBLE
                        recyclerViewMchezo.visibility = View.GONE
                    }
                }
                .addOnFailureListener { exception ->
                    Log.e(TAG, "Error getting user data", exception)
                    textViewNoMchezo.visibility = View.VISIBLE
                    recyclerViewMchezo.visibility = View.GONE
                }
        } else {
            Log.e(TAG, "com.example.account.User ID is null")
        }
    }
}
