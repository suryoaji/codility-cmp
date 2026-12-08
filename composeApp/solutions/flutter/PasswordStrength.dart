import 'package:flutter/material.dart';

final passwordRules = <(String, String, bool Function(String))>[
  ('rule-length', 'At least 8 characters', (p) => p.length >= 8),
  ('rule-digit', 'Contains a digit', (p) => p.contains(RegExp(r'\d'))),
  ('rule-upper', 'Contains an uppercase letter', (p) => p.contains(RegExp(r'[A-Z]'))),
  ('rule-symbol', 'Contains a symbol', (p) => p.contains(RegExp(r'[^A-Za-z0-9\s]'))),
];

String passwordStrength(String p) {
  if (p.isEmpty) return 'Enter a password';
  final met = passwordRules.where((r) => r.$3(p)).length;
  return met <= 1 ? 'Weak' : (met <= 3 ? 'Medium' : 'Strong');
}

/// Password field with a live checklist and a Weak / Medium / Strong label
/// (0–1, 2–3, 4 rules met). Show/Hide toggles masking.
class PasswordStrength extends StatefulWidget {
  const PasswordStrength({super.key});

  @override
  State<PasswordStrength> createState() => _PasswordStrengthState();
}

class _PasswordStrengthState extends State<PasswordStrength> {
  String password = '';
  bool visible = false;

  @override
  Widget build(BuildContext context) {
    final met = passwordRules.where((r) => r.$3(password)).length;
    final label = passwordStrength(password);
    final color = switch (label) {
      'Strong' => Colors.green.shade700,
      'Medium' => Colors.amber.shade800,
      _ => Theme.of(context).colorScheme.error,
    };
    return Column(mainAxisSize: MainAxisSize.min, crossAxisAlignment: CrossAxisAlignment.start, children: [
      TextField(
        key: const Key('password-input'),
        obscureText: !visible,
        onChanged: (v) => setState(() => password = v),
        decoration: InputDecoration(
          labelText: 'Password',
          suffixIcon: TextButton(
            key: const Key('password-toggle'),
            onPressed: () => setState(() => visible = !visible),
            child: Text(visible ? 'Hide' : 'Show'),
          ),
        ),
      ),
      const SizedBox(height: 8),
      LinearProgressIndicator(value: met / passwordRules.length, color: color),
      Text(label, key: const Key('strength-label'), style: TextStyle(color: color)),
      for (final (key, text, check) in passwordRules)
        Semantics(
          selected: check(password),
          child: Text('${check(password) ? '✓' : '○'} $text', key: Key(key)),
        ),
    ]);
  }
}
