package com.example.appprodutos.view

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.firebase.ui.auth.AuthMethodPickerLayout
import com.firebase.ui.auth.AuthUI
import com.firebase.ui.auth.ErrorCodes
import com.firebase.ui.auth.FirebaseAuthUIActivityResultContract
import com.firebase.ui.auth.data.model.FirebaseAuthUIAuthenticationResult
import com.google.firebase.auth.FirebaseAuth
import com.example.appprodutos.R

class LoginActivity : AppCompatActivity() {

    private val tag = "LoginActivity"

    private val signInLauncher = registerForActivityResult(
        FirebaseAuthUIActivityResultContract()
    ) { res ->
        this.onSignInResult(res)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val auth = FirebaseAuth.getInstance()
        if (auth.currentUser != null) {
            startMainActivity()
        } else if (savedInstanceState == null) {
            createSignInIntent()
        }
    }

    private fun createSignInIntent() {
        val providers = arrayListOf(
            AuthUI.IdpConfig.EmailBuilder().build(),
            AuthUI.IdpConfig.GoogleBuilder().build()
        )

        val customLayout = AuthMethodPickerLayout.Builder(R.layout.custom_login_layout)
            .setGoogleButtonId(R.id.google_button)
            .setEmailButtonId(R.id.email_button)
            .build()

        val signInIntent = AuthUI.getInstance()
            .createSignInIntentBuilder()
            .setAvailableProviders(providers)
            .setCredentialManagerEnabled(false)
            .setAuthMethodPickerLayout(customLayout)
            .setTheme(R.style.Theme_AppProdutos)
            .build()
        
        signInLauncher.launch(signInIntent)
    }

    private fun onSignInResult(result: FirebaseAuthUIAuthenticationResult) {
        val response = result.idpResponse
        if (result.resultCode == RESULT_OK) {
            Toast.makeText(this, "Login bem sucedido!", Toast.LENGTH_SHORT).show()
            startMainActivity()
        } else {
            if (response == null) {
                Log.w(tag, "Login cancelado pelo usuário")
                finish()
            } else {
                val error = response.error
                val errorCode = error?.errorCode
                
                Log.e(tag, "Erro no Login: $errorCode - ${error?.message}", error)
                
                when (errorCode) {
                    ErrorCodes.NO_NETWORK -> {
                        Toast.makeText(this, "Sem conexão com a internet", Toast.LENGTH_LONG).show()
                    }
                    else -> {
                        Toast.makeText(this, "Erro no Login: ${error?.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private fun startMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}
