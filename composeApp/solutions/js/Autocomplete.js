// Trie; each query walks to the prefix node, then DFS in sorted child
// order yields up to 3 words alphabetically.
class Trie {
  constructor() {
    this.root = { children: new Map(), word: null };
  }

  insert(word) {
    let node = this.root;
    for (const ch of word) {
      if (!node.children.has(ch)) node.children.set(ch, { children: new Map(), word: null });
      node = node.children.get(ch);
    }
    node.word = word;
  }

  suggest(prefix, limit = 3) {
    let node = this.root;
    for (const ch of prefix) {
      node = node.children.get(ch);
      if (!node) return [];
    }
    const out = [];
    const dfs = (n) => {
      if (out.length === limit) return;
      if (n.word !== null) out.push(n.word);
      for (const key of [...n.children.keys()].sort()) dfs(n.children.get(key));
    };
    dfs(node);
    return out;
  }
}

function solution(words, prefixes) {
  const trie = new Trie();
  words.split(/[ ,]/).filter((w) => w.trim()).forEach((w) => trie.insert(w));
  const ps = prefixes.split(/[ ,]/).filter((p) => p.trim());
  return `[${ps.map((p) => `[${trie.suggest(p).join(', ')}]`).join(', ')}]`;
}
