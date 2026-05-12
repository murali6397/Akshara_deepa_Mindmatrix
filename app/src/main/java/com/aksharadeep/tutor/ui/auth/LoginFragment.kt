package com.aksharadeep.tutor.ui.auth

import android.app.Activity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import com.aksharadeep.tutor.R
import com.aksharadeep.tutor.data.repository.AuthRepository
import com.aksharadeep.tutor.data.repository.PreferencesRepository
import com.aksharadeep.tutor.databinding.FragmentLoginBinding
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {
    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    fun signInWithGoogle(idToken: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            _loading.value = true
            authRepository.signInWithGoogle(idToken)
                .onSuccess { onSuccess() }
                .onFailure { e ->
                    val msg = if (e is kotlinx.coroutines.TimeoutCancellationException)
                        "Connection timed out. Check your internet and try again."
                    else
                        e.message ?: "Sign-in failed. Please try again."
                    onError(msg)
                }
            _loading.value = false
        }
    }

    fun signInAsGuest(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _loading.value = true
            // No Firebase call — guest mode is purely local, works offline instantly
            preferencesRepository.setGuestMode(true)
            _loading.value = false
            onSuccess()
        }
    }
}

@AndroidEntryPoint class LoginFragment : Fragment() {
    private var _b: FragmentLoginBinding? = null
    private val b get() = _b!!
    private val vm: LoginViewModel by viewModels()

    private val googleSignInLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            try {
                val account = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                    .getResult(ApiException::class.java)
                account.idToken?.let { idToken ->
                    vm.signInWithGoogle(idToken,
                        onSuccess = { navigateToDashboard() },
                        onError = { showError(it) }
                    )
                } ?: showError("No ID token received")
            } catch (e: ApiException) {
                showError("Google sign-in error: ${e.statusCode}")
            }
        }
    }

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentLoginBinding.inflate(i, c, false)
        return b.root
    }

    override fun onViewCreated(v: View, s: Bundle?) {
        super.onViewCreated(v, s)

        b.btnGoogleSignIn.setOnClickListener { launchGoogleSignIn() }
        b.btnGuestSignIn.setOnClickListener {
            vm.signInAsGuest(onSuccess = { navigateToDashboard() })
        }

        viewLifecycleOwner.lifecycleScope.launch {
            vm.loading.collect { loading ->
                b.tvLoading.visibility = if (loading) View.VISIBLE else View.GONE
                b.btnGoogleSignIn.isEnabled = !loading
                b.btnGuestSignIn.isEnabled = !loading
            }
        }
    }

    private fun launchGoogleSignIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .requestProfile()
            .build()
        googleSignInLauncher.launch(GoogleSignIn.getClient(requireActivity(), gso).signInIntent)
    }

    private fun navigateToDashboard() {
        findNavController().navigate(
            R.id.action_login_to_dashboard,
            null,
            androidx.navigation.NavOptions.Builder()
                .setPopUpTo(R.id.loginFragment, true)
                .build()
        )
    }

    private fun showError(msg: String) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
