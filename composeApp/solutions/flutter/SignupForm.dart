import 'package:flutter/material.dart';

final _email = RegExp(r'^[^@\s]+@[^@\s]+\.[^@\s]+$');

bool isValidEmail(String email) => _email.hasMatch(email.trim());

/// Email + password + confirm. Each error shows only once its field is
/// non-empty and invalid. Submit is enabled only when everything is valid
/// and replaces the form with "Welcome, <email>".
class SignupForm extends StatefulWidget {
  const SignupForm({super.key});

  @override
  State<SignupForm> createState() => _SignupFormState();
}

class _SignupFormState extends State<SignupForm> {
  String email = '', password = '', confirm = '';
  String? submitted;

  @override
  Widget build(BuildContext context) {
    if (submitted != null) return Text('Welcome, $submitted', key: const Key('signup-success'));
    final emailOk = isValidEmail(email);
    final passwordOk = password.length >= 8;
    final confirmOk = confirm.isNotEmpty && confirm == password;
    Widget error(String text, String key) =>
        Text(text, key: Key(key), style: TextStyle(color: Theme.of(context).colorScheme.error));

    return Column(mainAxisSize: MainAxisSize.min, crossAxisAlignment: CrossAxisAlignment.start, children: [
      TextField(
        key: const Key('email-input'),
        decoration: const InputDecoration(labelText: 'Email'),
        onChanged: (v) => setState(() => email = v),
      ),
      if (email.isNotEmpty && !emailOk) error('Enter a valid email', 'email-error'),
      TextField(
        key: const Key('password-input'),
        obscureText: true,
        decoration: const InputDecoration(labelText: 'Password'),
        onChanged: (v) => setState(() => password = v),
      ),
      if (password.isNotEmpty && !passwordOk) error('At least 8 characters', 'password-error'),
      TextField(
        key: const Key('confirm-input'),
        obscureText: true,
        decoration: const InputDecoration(labelText: 'Confirm password'),
        onChanged: (v) => setState(() => confirm = v),
      ),
      if (confirm.isNotEmpty && !confirmOk) error("Passwords don't match", 'confirm-error'),
      const SizedBox(height: 12),
      SizedBox(
        width: double.infinity,
        child: FilledButton(
          key: const Key('submit'),
          onPressed: emailOk && passwordOk && confirmOk ? () => setState(() => submitted = email.trim()) : null,
          child: const Text('Create account'),
        ),
      ),
    ]);
  }
}
