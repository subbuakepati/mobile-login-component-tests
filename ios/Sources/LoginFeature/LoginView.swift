#if os(iOS)
import SwiftUI

public struct LoginView: View {
    @StateObject private var vm: LoginViewModel

    public init(viewModel: LoginViewModel) {
        _vm = StateObject(wrappedValue: viewModel)
    }

    public var body: some View {
        VStack(spacing: 12) {

            if vm.state.isLockedOut {
                Text("Locked out. Try again in \(vm.state.lockoutSecondsRemaining)s")
                    .foregroundColor(.red)
                    .accessibilityLabel("Account locked out for \(vm.state.lockoutSecondsRemaining) seconds")
            }

            if let error = vm.state.errorMessage {
                Text(error)
                    .foregroundColor(.red)
                    .accessibilityLabel("Error: \(error)")
            }

            TextField("Email", text: Binding(get: { vm.state.email }, set: vm.setEmail))
                .autocapitalization(.none)
                .disableAutocorrection(true)
                .keyboardType(.emailAddress)
                .textFieldStyle(.roundedBorder)
                .accessibilityLabel("Email address")
                .accessibilityHint("Enter your email address")

            if !vm.state.email.isEmpty && !vm.state.isEmailValid {
                Text("Enter a valid email address")
                    .font(.caption)
                    .foregroundColor(.red)
            }

            SecureField("Password", text: Binding(get: { vm.state.password }, set: vm.setPassword))
                .textFieldStyle(.roundedBorder)
                .accessibilityLabel("Password")
                .accessibilityHint("Enter your password, minimum 6 characters")

            if !vm.state.password.isEmpty && !vm.state.isPasswordValid {
                Text("Password must be at least 6 characters")
                    .font(.caption)
                    .foregroundColor(.red)
            }

            Toggle("Remember me", isOn: Binding(get: { vm.state.rememberMe }, set: vm.setRememberMe))
                .accessibilityLabel("Remember me")
                .accessibilityHint("Keep me signed in on this device")

            Button("Login") { vm.loginTapped() }
                .disabled(!vm.state.canSubmit)
                .accessibilityLabel("Login")
                .accessibilityHint(vm.state.canSubmit ? "Double tap to sign in" : "Fill in email and password to enable")

            if vm.state.isLoading {
                ProgressView()
                    .accessibilityLabel("Signing in")
            }
        }
        .padding()
    }
}
#endif
