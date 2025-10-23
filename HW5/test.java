import java.io.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

// public class test {
//     public static void main(String[] args){
//         double tf = 4.0/66.0;
//         double idf = Math.log(1.5);
//         System.out.println(tf * idf);
//     }
    
//     // /Users/yeqinrong/Desktop/Java/HW5/corpus0.txt
// }

import java.util.*;

public class test {
    public static void main(String[] args) {
        // 創建一個 Map，其中 key 為 Integer，value 為 Double
        Map<Integer, Double> map = new HashMap<>();
        map.put(1, 2.9);
        map.put(2, 1.2);
        map.put(3, 4.8);
        map.put(4, 2.9);

        // 將 Map 的鍵值對轉換為列表
        List<Map.Entry<Integer, Double>> entryList = new ArrayList<>(map.entrySet());

        // 對列表中的鍵值對根據 double 值進行排序，從大到小排列，如果 double 值相同，則按照 int 值從小排到大
        Collections.sort(entryList, new Comparator<Map.Entry<Integer, Double>>() {
            public int compare(Map.Entry<Integer, Double> entry1, Map.Entry<Integer, Double> entry2) {
                // 首先根據 double 值降序排列
                int result = Double.compare(entry2.getValue(), entry1.getValue());
                // 如果 double 值相同，則根據 int 值升序排列
                if (result == 0) {
                    return entry1.getKey().compareTo(entry2.getKey());
                }
                return result;
            }
        });

        // 遍歷排序後的列表，並輸出對應的鍵值對
        System.out.println("Map entries sorted by value (descending), if double values are equal, sorted by key (ascending):");
        for (Map.Entry<Integer, Double> entry : entryList) {
            System.out.println("Key: " + entry.getKey() + ", Value: " + entry.getValue());
        }
    }
}
