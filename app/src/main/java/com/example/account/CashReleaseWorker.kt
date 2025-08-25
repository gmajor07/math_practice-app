import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.google.firebase.firestore.FirebaseFirestore
import android.util.Log
import com.example.account.User
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.DocumentSnapshot

class CashReleaseWorker(context: Context, workerParams: WorkerParameters) : Worker(context, workerParams) {

    override fun doWork(): Result {
        val db = FirebaseFirestore.getInstance()

        // Fetch all active users
        val usersRef = db.collection("users")
            .whereEqualTo("status", 1) // Only active users

        val userTask: Task<List<User>> = usersRef.get()
            .continueWith { task ->
                if (task.isSuccessful) {
                    val documents = task.result?.documents ?: emptyList()
                    documents.mapNotNull { it.toObject(User::class.java) }
                } else {
                    Log.e("CashReleaseWorker", "Error fetching users: ${task.exception?.message}")
                    emptyList<User>()
                }
            }

        val users = try {
            Tasks.await(userTask) // Wait for users query to complete
        } catch (e: Exception) {
            Log.e("CashReleaseWorker", "Error waiting for users task: ${e.message}")
            return Result.failure()
        }

        val tasks = users.map { user ->
            fetchAndUpdateCashStatus(user, db)
        }

        // Wait for all fetch and update tasks to complete
        return try {
            Tasks.await(Tasks.whenAll(tasks))
            Result.success()
        } catch (e: Exception) {
            Log.e("CashReleaseWorker", "Error waiting for fetch and update tasks: ${e.message}")
            Result.failure()
        }
    }

    private fun fetchAndUpdateCashStatus(user: User, db: FirebaseFirestore): Task<Void> {
        val mchezoRef = db.collection("mchezoCollection")
            .whereEqualTo("group", user.group)
            .whereEqualTo("status", "started")

        return mchezoRef.get()
            .continueWith { task ->
                if (task.isSuccessful) {
                    val documents = task.result?.documents ?: emptyList()
                    val totalAmount = calculateTotalAmount(documents)
                    updateUserCashStatus(user.id, totalAmount, db)
                } else {
                    Log.e("CashReleaseWorker", "Error fetching Mchezo: ${task.exception?.message}")
                }
                null
            }
    }

    private fun calculateTotalAmount(mchezoDocuments: List<DocumentSnapshot>): Long {
        return mchezoDocuments.sumOf { document ->
            document.getLong("amount") ?: 0L
        }
    }

    private fun updateUserCashStatus(userId: String, totalAmount: Long, db: FirebaseFirestore): Task<Void> {
        val userRef = db.collection("users").document(userId)

        return userRef.get()
            .continueWith { task ->
                if (task.isSuccessful) {
                    val currentCashStatus = task.result?.getLong("cashStatus") ?: 0L
                    val newCashStatus = currentCashStatus + totalAmount

                    userRef.update("cashStatus", newCashStatus)
                        .addOnSuccessListener {
                            Log.d("CashReleaseWorker", "Cash status updated successfully for $userId")
                        }
                        .addOnFailureListener { e ->
                            Log.e("CashReleaseWorker", "Failed to update cash status: ${e.message}")
                        }
                } else {
                    Log.e("CashReleaseWorker", "Failed to fetch user data: ${task.exception?.message}")
                }
                null
            }
    }
}
