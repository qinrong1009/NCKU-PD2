import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;


public class TFIDFCalculator {
    public static void main(String[] args) {
        
		    // 讀取文件
        String filePathString = args[0];
        Path filePath = Paths.get(filePathString);
        String Content = "";
        String testcase = "";
        String testcaseFilename = args[1];
        try {
            Content = Files.readString(filePath);
            testcase = Files.readString(Paths.get(testcaseFilename));
        }
        catch (IOException e) {
            System.err.println("無法讀取文件");
            e.printStackTrace();
            return;
        }
        TextProcessor TextProcessor = new TextProcessor();
        TextProcessor.Phrser(Content);
        TextProcessor.devide();
        Testcase Testcase = new Testcase(testcase);
        Testcase.compute();
    }
}

class TextProcessor{
    public String phrseString = "";//去掉非字母的字串
    public static int docNum = 0;//文本數
    public static List<TrieNode> Tree = new ArrayList<>();//每個文本樹的List
    public static List<Integer> TreeCount = new ArrayList<>();//每個文本字詞數總和

    public void Phrser(String Content){//去掉非字母、符號，但保留換行
        this.phrseString = this.phrseString.concat(Content);
        this.phrseString = this.phrseString.toLowerCase().replaceAll("[^a-z\n]", " ");
    }
    public void devide(){
        String[] sentences = this.phrseString.split("\n");
        this.docNum = sentences.length/5;
        Trie Trie = new Trie();
        for (int i = 0; i < sentences.length/5; i++) {//i = 0,1,2...
            TrieNode root = new TrieNode();
            int tempCount = 0;
            for (int j = 5*i; j < 5*i+5; j++) {
                String[] words = sentences[j].split("[\\s\\t]+");
                for (String word : words) {
                    if(!word.equals("")){
                        Trie.insert(root, word);
                        tempCount += 1;
                    }
                }
            }
            this.Tree.add(root);
            this.TreeCount.add(tempCount);
        }
    }
}

class TrieNode {
    TrieNode[] children = new TrieNode[26];
    boolean isEndOfWord = false;
    int Count = 0;
}

class Trie {//TrieNode root = new TrieNode();
    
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

    public int lookupTimes(TrieNode root, String word) {// 搜尋 Trie 中該單詞出現的次數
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
}

class Testcase{
    String[] testcase;
    String[] words; 
    String[] number;
    TF_IDF TF_IDF = new TF_IDF();
    Write_to_file Write = new Write_to_file();
    public Testcase(String text){
        this.testcase = text.split("\n");
        this.words = testcase[0].split(" ");
        this.number = testcase[1].split(" ");
    }
    public void compute(){
        String output = "";
         for (int i = 0; i < number.length; i++) {
             String transformer = String.format("%.5f", TF_IDF.tfIdfCalculate(Integer.parseInt(number[i]), words[i]));
             output = output.concat(transformer);
             if(i + 1 != number.length){
                 output = output.concat(" ");
             }
         }
         Write.write(output);
    }
}


class TF_IDF{
    Trie Trie = new Trie();
    TextProcessor TextProcessor = new TextProcessor();
    double totalNum = TextProcessor.docNum;

    public double tf(int number, String term) { //=> 要把文本封裝成List<String>
        TrieNode root = TextProcessor.Tree.get(number);
        double number_term_in_doc = Trie.lookupTimes(root, term);
        double size = TextProcessor.TreeCount.get(number);
        // System.out.println(number_term_in_doc);
        // System.out.println(size);
        return number_term_in_doc / size;
    }

    public double idf(String term) {//=>再把文本放到List裡
        double number_doc_contain_term = 0;
        for (TrieNode root : TextProcessor.Tree) {
            if(Trie.search(root, term)){
                number_doc_contain_term += 1;
            }
        }
        return Math.log(this.totalNum / number_doc_contain_term);
    }

    public double tfIdfCalculate(int number, String term) {
        return tf(number, term) * idf(term);
    }
}

class Write_to_file{
    public void write(String content){
        //寫入文件
        try {
            String output = "output.txt";
            File file = new File(output);
            if (!file.exists()) {
                file.createNewFile();
            }
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
                bw.write(content);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}


