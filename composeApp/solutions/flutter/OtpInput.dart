import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

/// 6-digit code entry. One hidden TextField drives six boxes, which gives
/// auto-advance, backspace and paste for free. Digits only. A full code is
/// checked at once: correct → "Verified"; wrong → message and the boxes clear.
class OtpInput extends StatefulWidget {
  const OtpInput({super.key, this.length = 6, this.correctCode = '123456'});

  final int length;
  final String correctCode;

  @override
  State<OtpInput> createState() => _OtpInputState();
}

class _OtpInputState extends State<OtpInput> {
  final _controller = TextEditingController();
  late String _status = 'Enter the ${widget.length}-digit code';

  void _onChanged(String raw) {
    final digits = raw.replaceAll(RegExp(r'\D'), '');
    final code = digits.length > widget.length ? digits.substring(0, widget.length) : digits;
    setState(() {
      if (code.length == widget.length && code != widget.correctCode) {
        _status = 'Wrong code, try again';
        _controller.text = '';
      } else {
        _status = code.length == widget.length ? 'Verified' : 'Enter the ${widget.length}-digit code';
        if (_controller.text != code) _controller.text = code;
      }
    });
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final code = _controller.text;
    return Column(mainAxisSize: MainAxisSize.min, children: [
      Stack(alignment: Alignment.center, children: [
        Row(mainAxisSize: MainAxisSize.min, children: [
          for (var i = 0; i < widget.length; i++)
            Container(
              width: 42,
              height: 52,
              margin: const EdgeInsets.all(4),
              alignment: Alignment.center,
              decoration: BoxDecoration(
                border: Border.all(width: i == code.length ? 2 : 1),
                borderRadius: BorderRadius.circular(8),
              ),
              child: Text(i < code.length ? code[i] : '', key: Key('otp-box-$i'), style: const TextStyle(fontSize: 22)),
            ),
        ]),
        Positioned.fill(
          child: Opacity(
            opacity: 0, // the real input sits invisibly on top of the boxes
            child: TextField(
              key: const Key('otp-field'),
              controller: _controller,
              keyboardType: TextInputType.number,
              inputFormatters: [FilteringTextInputFormatter.digitsOnly],
              onChanged: _onChanged,
            ),
          ),
        ),
      ]),
      Text(_status, key: const Key('otp-status')),
      TextButton(key: const Key('otp-clear'), onPressed: () => _onChanged(''), child: const Text('Clear')),
    ]);
  }
}
