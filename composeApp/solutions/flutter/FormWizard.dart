import 'package:flutter/material.dart';

final _email = RegExp(r'^[^@\s]+@[^@\s]+\.[^@\s]+$');

/// Three steps: Account (email), Profile (name, age 18–120), Review.
/// Fields live above the steps (in this State), so Back never loses input.
/// Next is enabled only when the current step is valid.
class FormWizard extends StatefulWidget {
  const FormWizard({super.key});

  @override
  State<FormWizard> createState() => _FormWizardState();
}

class _FormWizardState extends State<FormWizard> {
  int _step = 1;
  final _emailCtl = TextEditingController();
  final _nameCtl = TextEditingController();
  final _ageCtl = TextEditingController();
  bool _done = false;

  bool get _emailOk => _email.hasMatch(_emailCtl.text.trim());

  bool get _ageOk {
    final age = int.tryParse(_ageCtl.text);
    return age != null && age >= 18 && age <= 120;
  }

  bool get _stepValid => switch (_step) {
        1 => _emailOk,
        2 => _nameCtl.text.trim().isNotEmpty && _ageOk,
        _ => true,
      };

  @override
  void dispose() {
    _emailCtl.dispose();
    _nameCtl.dispose();
    _ageCtl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    if (_done) return Text('Account created for ${_nameCtl.text.trim()}', key: const Key('wiz-done'));
    void refresh(String _) => setState(() {});
    return Column(mainAxisSize: MainAxisSize.min, crossAxisAlignment: CrossAxisAlignment.start, children: [
      Text('Step $_step of 3', key: const Key('wiz-step')),
      LinearProgressIndicator(value: _step / 3),
      if (_step == 1) ...[
        TextField(key: const Key('wiz-email'), controller: _emailCtl, onChanged: refresh,
            decoration: const InputDecoration(labelText: 'Email')),
        if (_emailCtl.text.isNotEmpty && !_emailOk) const Text('Enter a valid email', key: Key('wiz-error')),
      ],
      if (_step == 2) ...[
        TextField(key: const Key('wiz-name'), controller: _nameCtl, onChanged: refresh,
            decoration: const InputDecoration(labelText: 'Name')),
        TextField(key: const Key('wiz-age'), controller: _ageCtl, onChanged: refresh,
            keyboardType: TextInputType.number, decoration: const InputDecoration(labelText: 'Age')),
        if (_ageCtl.text.isNotEmpty && !_ageOk) const Text('Age must be 18–120', key: Key('wiz-error')),
      ],
      if (_step == 3)
        Text('Email: ${_emailCtl.text.trim()}\nName: ${_nameCtl.text.trim()}\nAge: ${_ageCtl.text}',
            key: const Key('wiz-summary')),
      Row(children: [
        OutlinedButton(key: const Key('wiz-back'), onPressed: _step > 1 ? () => setState(() => _step--) : null,
            child: const Text('Back')),
        const SizedBox(width: 8),
        if (_step < 3)
          FilledButton(key: const Key('wiz-next'), onPressed: _stepValid ? () => setState(() => _step++) : null,
              child: const Text('Next'))
        else
          FilledButton(key: const Key('wiz-submit'), onPressed: () => setState(() => _done = true),
              child: const Text('Submit')),
      ]),
    ]);
  }
}
