/// Trie; each query walks to the prefix node, then DFS in sorted child
/// order yields up to 3 words alphabetically.
class TrieNode {
  final children = <String, TrieNode>{};
  String? word;
}

class Trie {
  final _root = TrieNode();

  void insert(String word) {
    var node = _root;
    for (final ch in word.split('')) {
      node = node.children.putIfAbsent(ch, () => TrieNode());
    }
    node.word = word;
  }

  List<String> suggest(String prefix, [int limit = 3]) {
    var node = _root;
    for (final ch in prefix.split('')) {
      final next = node.children[ch];
      if (next == null) return [];
      node = next;
    }
    final out = <String>[];
    void dfs(TrieNode n) {
      if (out.length == limit) return;
      if (n.word != null) out.add(n.word!);
      for (final key in n.children.keys.toList()..sort()) {
        dfs(n.children[key]!);
      }
    }

    dfs(node);
    return out;
  }
}

String solution(String words, String prefixes) {
  final trie = Trie();
  for (final w in words.split(RegExp(r'[ ,]')).where((w) => w.trim().isNotEmpty)) {
    trie.insert(w);
  }
  final ps = prefixes.split(RegExp(r'[ ,]')).where((p) => p.trim().isNotEmpty);
  return '[${ps.map((p) => '[${trie.suggest(p).join(', ')}]').join(', ')}]';
}
