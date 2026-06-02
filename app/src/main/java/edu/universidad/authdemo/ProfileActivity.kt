package edu.universidad.authdemo

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions

class ProfileActivity : AppCompatActivity() {

    private lateinit var googleSignInClient: GoogleSignInClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.web_client_id))
            .requestEmail()
            .requestProfile()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)

        val account = GoogleSignIn.getLastSignedInAccount(this)

        if (account == null) {
            backToLogin()
            return
        }

        val ivAvatar = findViewById<ImageView>(R.id.ivAvatar)
        val tvGreeting = findViewById<TextView>(R.id.tvGreeting)
        val tvEmail = findViewById<TextView>(R.id.tvEmail)
        val tvId = findViewById<TextView>(R.id.tvId)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        tvGreeting.text = "¡Hola, ${account.displayName}!"
        tvEmail.text = account.email
        tvId.text = "ID Google: ${account.id ?: "No disponible"}"

        Glide.with(this)
            .load(account.photoUrl)
            .placeholder(android.R.drawable.sym_def_app_icon)
            .error(android.R.drawable.sym_def_app_icon)
            .circleCrop()
            .into(ivAvatar)

        btnLogout.setOnClickListener {
            googleSignInClient.signOut().addOnCompleteListener {
                backToLogin()
            }
        }
    }

    private fun backToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
}