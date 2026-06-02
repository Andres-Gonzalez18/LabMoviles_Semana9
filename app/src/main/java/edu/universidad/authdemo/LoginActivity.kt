package edu.universidad.authdemo

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.SignInButton
import com.google.android.gms.common.api.ApiException

class LoginActivity : AppCompatActivity() {

    private lateinit var googleSignInClient: GoogleSignInClient

    private val signInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->

        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)

        try {
            val account = task.getResult(ApiException::class.java)

            Log.d(
                "AuthDemo",
                "Login correcto: ${account.email}, idToken=${account.idToken?.take(20)}..."
            )

            navigateToProfile()

        } catch (e: ApiException) {
            Log.e("AuthDemo", "Error en Google Sign-In: ${e.statusCode}")
            Toast.makeText(
                this,
                "Error al iniciar sesión: ${e.statusCode}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.web_client_id))
            .requestEmail()
            .requestProfile()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)

        val cuentaActiva = GoogleSignIn.getLastSignedInAccount(this)

        if (cuentaActiva != null) {
            navigateToProfile()
            return
        }

        val btnGoogle = findViewById<SignInButton>(R.id.btnGoogleSignIn)

        btnGoogle.setSize(SignInButton.SIZE_WIDE)

        btnGoogle.setOnClickListener {
            signInLauncher.launch(googleSignInClient.signInIntent)
        }
    }

    private fun navigateToProfile() {
        val intent = Intent(this, ProfileActivity::class.java)
        startActivity(intent)
        finish()
    }
}