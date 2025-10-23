import java.io.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

public class Indexer implements Serializable {
	private static final long serialVersionUID = 1L;

    String filePathString = "";
    public Indexer(String filePathString){
        this.filePathString = this.filePathString.concat(filePathString);
    }

    TextProcessor textProcessor = new TextProcessor();
    public void main() {
        Path filePath = Paths.get(filePathString);
        String Content = "";
        try {
            Content = Files.readString(filePath);
        }
        catch (IOException e) {
            System.err.println("無法讀取文件");
            e.printStackTrace();
            return;
        }

        textProcessor.Phrser(Content);
        textProcessor.devide();
    }
    public TextProcessor get_TP(){
        return textProcessor;
    }
    
}

class TextProcessor implements Serializable{
    public String phrseString = "";//去掉非字母的字串
    public int docNum = 0;//文本數
    public List<TrieNode> Tree = new ArrayList<>();//每個文本樹的List
    public List<Integer> TreeCount = new ArrayList<>();//每個文本字詞數總和
    public TrieNode numTrie = new TrieNode();//記錄每個詞在幾個文本出現過

    public void Phrser(String Content){//去掉非字母、符號，但保留換行
        this.phrseString = this.phrseString.concat(Content);
        this.phrseString = this.phrseString.toLowerCase().replaceAll("[^a-z\n]", " ");
    }
    public void devide(){
        String[] sentences = this.phrseString.split("\n");
        this.docNum = sentences.length/5;
        Trie Trie = new Trie();
        for (int i = 0; i < sentences.length/5; i++) {//每一個文本
            TrieNode root = new TrieNode();
            int tempCount = 0;//總共有幾個字
            for (int j = 5*i; j < 5*i+5; j++) {//五行五行
                String[] words = sentences[j].split("[\\s\\t]+");
                for (String word : words) {
                    if(!word.equals("")){
                        Trie.insert(root, word);
                        tempCount += 1;
                        if(Trie.lookupCount(root, word) == 1){//test
                            Trie.insertNum(this.numTrie, word);
                            Trie.addSet(this.numTrie, word, i);
                        }
                    }
                }
            }
            this.Tree.add(root);
            this.TreeCount.add(tempCount);
        }
    }
}

class TrieNode implements Serializable{
    TrieNode[] children = new TrieNode[26];
    boolean isEndOfWord = false;
    int Count = 0;//每個文本計算出現幾次
    int times = 0;//計算有幾個文本出現過
    Set<Integer> set = new HashSet<>();
}

class Trie implements Serializable{//TrieNode root = new TrieNode();
    
    public void insert(TrieNode root, String word) {// 插入一個單詞到 Trie
        TrieNode node = root;
        for (char c : word.toCharArray()) {
            if (node.children[c - 'a'] == null) {
                node.children[c - 'a'] = new TrieNode();
            }
            node = node.children[c - 'a'];
        }
        node.isEndOfWord = true;
        node.Count += 1;
    }

    public void insertNum(TrieNode root, String word) {// 插入一個單詞到 Trie
        TrieNode node = root;
        for (char c : word.toCharArray()) {
            if (node.children[c - 'a'] == null) {
                node.children[c - 'a'] = new TrieNode();
            }
            node = node.children[c - 'a'];
        }
        node.isEndOfWord = true;
        node.times += 1;
    }

    public boolean search(TrieNode root, String word) {// 搜尋 Trie 中是否存在該單詞
        TrieNode node = root;
        for (char c : word.toCharArray()) {
            node = node.children[c - 'a'];
            if (node == null) {
                return false;
            }
        }
        return node.isEndOfWord;
    }

    public int lookupCount(TrieNode root, String word) {// 搜尋 Trie 中該單詞出現的次數
        TrieNode node = root;
        if(search(root, word)){
            for (char c : word.toCharArray()) {
                node = node.children[c - 'a'];
            }
            return node.Count;
        }else{
            return 0;
        }
        
    }

    public int lookupTimes(TrieNode root,String word) {// 搜尋 numTrie 中該單詞在幾個文本出現過
        TrieNode node = root;
        if(search(node, word)){
            for (char c : word.toCharArray()) {
                node = node.children[c - 'a'];
            }
            return node.times;
        }else{
            return 0;
        }
    }

    public void addSet(TrieNode root, String word,int num) {//把有出現這個字的文本加到集合
        TrieNode node = root;
        for (char c : word.toCharArray()) {
            if (node.children[c - 'a'] == null) {
                node.children[c - 'a'] = new TrieNode();
            }
            node = node.children[c - 'a'];
        }
        node.isEndOfWord = true;
        node.set.add(num);
    }
}