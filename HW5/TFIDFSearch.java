import java.io.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.util.Map;
import java.util.Collections;
import java.util.Comparator;
import java.util.Map.Entry;

public class TFIDFSearch {
    public static void main(String[] args){
        String testFileName = args[0].concat(".ser");
        String testcaseString = args[1];
        Path testcasePath = Paths.get(testcaseString);
        String Content = "";
        try {
            Content = Files.readString(testcasePath);
        }
        catch (IOException e) {
            System.err.println("無法讀取文件");
            e.printStackTrace();
            return;
        }
        try (
            FileInputStream fis = new FileInputStream(testFileName);
            BufferedInputStream bis = new BufferedInputStream(fis);
            ObjectInputStream ois = new ObjectInputStream(bis)
        ) {
            Indexer deserializedIdx = (Indexer) ois.readObject();
            TextProcessor textProcessor = deserializedIdx.get_TP();
            Testcase testcase = new Testcase(Content, textProcessor);
            testcase.setting();
            testcase.process();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException c) {
            c.printStackTrace();
        }
        // try {
        //     FileInputStream fis = new FileInputStream(testFileName);
        //     ObjectInputStream ois = new ObjectInputStream(fis);
        //     Indexer deserializedIdx = (Indexer) ois.readObject();
        //     ois.close();
        //     fis.close();
        //     TextProcessor textProcessor = deserializedIdx.get_TP();
        //     Testcase testcase = new Testcase(Content,textProcessor);
        //     testcase.setting();
        //     testcase.process();
        // } catch (IOException e) {
        //     e.printStackTrace();
        // } catch (ClassNotFoundException c) {
        //     c.printStackTrace();
        // }
    }
}

class Testcase{
    public int n = 0;
    public int queryNum = 0;//有幾個query
    public String Content = ""; 
    Trie2 trie = new Trie2();
    TextProcessor textProcessor;
    public Testcase(String Content,TextProcessor textProcessor){
        this.Content = Content;
        this.textProcessor = textProcessor;
    }
    public List<Integer> AndOr = new ArrayList<>();//1是And 2是Or 3是一個字
    public List<String[]> queryWords = new ArrayList<>();//每行query
    public void setting(){
        String[] sentences = this.Content.split("\n");
        this.n = Integer.parseInt(sentences[0]);
        this.queryNum = sentences.length - 1;
        for (int i = 1; i < sentences.length; i++) {
            String[] words = sentences[i].split("[\\s\\t]+");
            this.queryWords.add(words);
            if(words.length == 1){
                this.AndOr.add(3);
            }else if(words[1].equals("AND")){
                this.AndOr.add(1);
            }else{
                this.AndOr.add(2);
            }
        }
    }
    public void process(){
        String output = "";
        for (int i = 0; i < this.queryNum; i++) {
            if(this.AndOr.get(i) == 1){//AND
                output = output.concat(AND(this.textProcessor, queryWords.get(i))).concat("\n");
            }else if (this.AndOr.get(i) == 3) {//1 word
                output = output.concat(OneWord(textProcessor, queryWords.get(i))).concat("\n");
            }else{//OR
                output = output.concat(OR(this.textProcessor, queryWords.get(i))).concat("\n");
            }
        }
        Write_to_file Write = new Write_to_file();
        Write.write(output);
    }
    public String AND(TextProcessor textProcessor,String[] words){//交集
        TF_IDF compute = new TF_IDF(textProcessor);
        Set<Integer> intersectionSet = new HashSet<>(trie.lookupSet(textProcessor.numTrie, words[0]));
        for (int i = 2; i < words.length; i=i+2) {//奇數是字，偶數是AND
            intersectionSet.retainAll(trie.lookupSet(textProcessor.numTrie, words[i]));
        }
        int k = intersectionSet.size();
        if (k == 0) {
            return Kis0(this.n);
        }else{
            Map<Integer,Double> tfidf = new HashMap<>();
            for (int num : intersectionSet) {
                double temp = 0;
                for (int i = 0; i < words.length; i=i+2) {
                    temp = temp + compute.tfIdfCalculate(num, words[i]);
                    // System.out.println(temp);
                }
                tfidf.put(num, temp);
            }
            return ranking(tfidf, this.n, k);
        }
    }
    public String OR(TextProcessor textProcessor,String[] words){//聯集
        TF_IDF compute = new TF_IDF(textProcessor);
        Set<Integer> unionSet = new HashSet<>(trie.lookupSet(textProcessor.numTrie, words[0]));
        for (int i = 2; i < words.length; i=i+2) {//奇數是字，偶數是OR
            unionSet.addAll(trie.lookupSet(textProcessor.numTrie, words[i]));
        }
        int k = unionSet.size();
        Map<Integer,Double> tfidf = new HashMap<>();
        for (int num : unionSet) {
            double temp = 0;
            for (int i = 0; i < words.length; i=i+2) {
                temp = temp + compute.tfIdfCalculate(num, words[i]);
                // System.out.println(temp);
            }
            tfidf.put(num, temp);
        }
        return ranking(tfidf, this.n, k);
    }
    public String OneWord(TextProcessor textProcessor,String[] words){//交集
        TF_IDF compute = new TF_IDF(textProcessor);
        Set<Integer> set = new HashSet<>(trie.lookupSet(textProcessor.numTrie, words[0]));
        int k = set.size();
        if(k == 0){
            return Kis0(this.n);
        }else{
            Map<Integer,Double> tfidf = new HashMap<>();
            for (int num : set) {
                double temp = compute.tfIdfCalculate(num, words[0]);
                tfidf.put(num, temp);
            }
            return ranking(tfidf, this.n, k);
        }

    }
    public String ranking(Map<Integer,Double> tfidf,int n,int k){
        List<Map.Entry<Integer, Double>> entryList = new ArrayList<>(tfidf.entrySet());
        Collections.sort(entryList, new Comparator<Map.Entry<Integer, Double>>() {
            public int compare(Map.Entry<Integer, Double> entry1, Map.Entry<Integer, Double> entry2) {
                int result = Double.compare(entry2.getValue(), entry1.getValue());// 首先根據 double 值降序排列
                if (result == 0) {// 如果 double 值相同，則根據 int 值升序排列
                    return entry1.getKey().compareTo(entry2.getKey());
                }
                return result;
            }
        });
        String ans = "";
        if(n < k || n == k){
            //System.out.println("1");
            int count = 1;
            for (Map.Entry<Integer, Double> entry : entryList) {
                ans = ans.concat(Integer.toString(entry.getKey()));
                if (count != n) {
                    ans = ans.concat(" ");
                    count += 1;
                }else{
                    break;
                }
            }
        }else{//n>k
            //System.out.println("2");
            for (Map.Entry<Integer, Double> entry : entryList) {
                ans = ans.concat(Integer.toString(entry.getKey()));
                ans = ans.concat(" ");
            }
            for (int i = 0; i < n-k; i++) {
                if (i == 0) {
                    ans = ans.concat("-1");
                }else{
                    ans = ans.concat(" -1");
                }
            }
        }
        return ans;
    }
    public String Kis0(int n){
        String ans = "";
        for (int i = 0; i < n; i++) {
            if (i == 0) {
                ans = ans.concat("-1");
            }else{
                ans = ans.concat(" -1");
            }
        }
        return ans;
    }
}

class Trie2{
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

    public Set<Integer> lookupSet(TrieNode root, String word) {// 插入一個單詞到 Trie
        TrieNode node = root;
        if (search(node, word)) {
            for (char c : word.toCharArray()) {
                node = node.children[c - 'a'];
            }
        }
        return node.set;
    }
}


class TF_IDF{
    Trie2 Trie = new Trie2();
    TextProcessor textProcessor;
    double totalNum;

    public TF_IDF(TextProcessor textProcessor){
        this.textProcessor = textProcessor;
        this.totalNum = textProcessor.docNum;
    }
    
    public double tf(int number, String term) {
        TrieNode root = textProcessor.Tree.get(number);
        double number_term_in_doc = Trie.lookupCount(root, term);
        double size = textProcessor.TreeCount.get(number);
        // System.out.println("tf" + number_term_in_doc / size);
        return number_term_in_doc / size;
    }

    public double idf(String term) {
        double number_doc_contain_term = Trie.lookupTimes(textProcessor.numTrie, term);
        if (number_doc_contain_term == 0) {
            return 0;
        }else{
            // System.out.println("idf"+ Math.log(this.totalNum / number_doc_contain_term));
            return Math.log(this.totalNum / number_doc_contain_term);
        }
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