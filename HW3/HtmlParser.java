import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.jsoup.Jsoup;
import org.jsoup.nodes.*;
import org.jsoup.select.*;

public class HtmlParser {
    public static void main(String[] args) {
        int mode = Integer.parseInt(args[0]);
        if (mode == 0){
            webCrawler webCrawler = new webCrawler();
            webCrawler.catcher();
            webCrawler.writer();
        }else if (mode == 1) {
            int task = Integer.parseInt(args[1]);
            if (task == 0){//爬蟲
                task0 task0 = new task0();
                task0.scanner();
            }else{//分析
                String subject = args[2];
                int start = Integer.parseInt(args[3]);
                int end = Integer.parseInt(args[4]);
                if(task == 1){
                    task1 task1 = new task1(subject, start, end);
                    task1.dataProcessing();
                    task1.output();
                }else if (task == 2) {
                    task2 task2 = new task2(subject, start, end);
                    task2.dataProcessing();
                    task2.output();
                }else if (task == 3){
                    task3 task3 = new task3(start, end);
                    task3.dataProcessing();
                }else if (task == 4){
                    task4 task4 = new task4(subject, start, end);
                    task4.dataProcessing();
                    task4.output();
                }
            }
        }
    }
}

class analyzeMode{
    public Map<String, ArrayList<Double>> stock = new HashMap<>();
    ArrayList<String> Order = new ArrayList<>();
    public void sorter(){
        try{
            String data = Files.readString(Paths.get("data.csv"));
            String[] lines = data.split("\n");
            //－－－－－－－－－－－－--處理名稱－－－－－－－－－－－－－－－－
            String[] names = lines[0].split(",");
            for (String name : names) {
                this.Order.add(name);//記錄股票的順序
                ArrayList<Double> list = new ArrayList<>();
                this.stock.put(name, list);//股票名稱作為key，設置Map
            }//－－－－－－－－－－－－-處理數值－－－－－－－－－－－－－－－-
            for (String line : lines) {
                if(line.equals(lines[0])){continue;};//跳過名稱
                String[] nums = line.split(",");//分割出數值
                for (int i = 0; i < nums.length; i++) {
                    String name = this.Order.get(i);
                    ArrayList<Double> list = this.stock.get(name);
                    list.add(Double.parseDouble(nums[i]));
                }
            }//－－－－－－－－－－－－－－－－－－－－－－－－－－－－－－－－
        }catch (IOException e){
            e.printStackTrace();
        }
    }
}

class task4{
    String subject;
    int start = 0;
    int end = 0;
    double n = 0;
    double t_avg = 0, Y_avg = 0;
    double b1 = 0, b0 = 0;
    public task4(String subject,int start,int end){
        this.subject = subject;
        this.start = start;
        this.end = end;
        this.n =  end - start + 1;
    }
    public void dataProcessing(){
        analyzeMode analyzeMode = new analyzeMode();
        analyzeMode.sorter();
        ArrayList<Double> list = analyzeMode.stock.get(this.subject);
        double t_temp = 0, Y_temp = 0;
        for (int i = start-1; i < end; i++) {//算平均
            t_temp = t_temp + (i + 1);
            Y_temp = Y_temp + list.get(i);
        }
        this.t_avg = (t_temp/this.n);
        this.Y_avg = Y_temp/this.n;
        this.b1 = calculateB1(list,this.start,this.end);
        this.b0 = calculateB0(list,this.start,this.end);
    }  
    public double calculateB1(ArrayList<Double> list, int start, int end){
        double upper = 0, lower = 0, ans = 0;
        for (int i = start - 1; i < end; i++) {
            upper = upper + (i + 1 - this.t_avg)*(list.get(i) - this.Y_avg);
            lower = lower + (i + 1 - this.t_avg)*(i + 1 - this.t_avg);
        }
        ans = upper/lower;
        //ans = (int) (ans * 100 + 0.5) / 100.0; 
        return ans;
    }
    public double calculateB0(ArrayList<Double> list, int start, int end){
        double ans = 0;
        ans = this.Y_avg - this.b1*this.t_avg;
        //ans = (int) (ans * 100 + 0.5) / 100.0; 
        return ans;
    }
    public void output(){
        if(this.b0 > 0){
            this.b0 = (int) (this.b0 * 100 + 0.5) / 100.0;
        }else{
            this.b0 = (int) (this.b0 * 100 - 0.5) / 100.0;
        }
        if (this.b1 > 0){
            this.b1 = (int) (this.b1 * 100 + 0.5) / 100.0;
        }else{
            this.b1 = (int) (this.b1 * 100 - 0.5) / 100.0;
        }
        String content = "";
        content = content.concat(this.subject).concat(",").concat(Integer.toString(this.start)).concat(",").concat(Integer.toString(this.end)).concat("\n");
        if (this.b0 % 1 == 0 || this.b1 % 1 == 0){
            if(this.b0 % 1 == 0){
                if(this.b1 % 1 == 0){//both .0
                    int b0 = (int) this.b0;
                    int b1 = (int) this.b1;
                    content = content.concat(Integer.toString(b1)).concat(",").concat(Integer.toString(b0));
                }else{
                    int b0 = (int) this.b0;
                    content = content.concat(Double.toString(this.b1)).concat(",").concat(Integer.toString(b0));
                }
            }else{
                int b1 = (int) this.b1;
                content = content.concat(Integer.toString(b1)).concat(",").concat(Double.toString(this.b0));
            }
        }else{
            content = content.concat(Double.toString(this.b1)).concat(",").concat(Double.toString(this.b0));
        }
        
        try{
            File file = new File("output.csv");
            if (!file.exists()) {
                file.createNewFile();
            }
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
                    bw.write(content);
                    bw.newLine();
            }
        }catch (IOException e) {
            e.printStackTrace();
        }
    }
}

class task3{
    int start = 0;
    int end = 0;
    Map<String, Double> Ans = new HashMap<>();
    String[] rank = new String[3];{
    rank[0] = "";
    rank[1] = "";
    rank[2] = "";}
    public task3(int start,int end){
        this.start = start;
        this.end = end;
    } 
    public void dataProcessing(){
        analyzeMode analyzeMode = new analyzeMode();
        analyzeMode.sorter();
        Map<String, ArrayList<Double>> stock = analyzeMode.stock;
        for (Map.Entry<String, ArrayList<Double>> entry : stock.entrySet()) {
            String key = entry.getKey();
            ArrayList<Double> values = entry.getValue();
            task2 task2 = new task2(key, this.start, this.end);
            double ans = task2.calculate(values, this.start, this.end);
            this.Ans.put(key, ans);
        }
        double first = 0, second = 0, third = 0;//排序
        for (Map.Entry<String, Double> entry : Ans.entrySet()) {
            String key = entry.getKey();
            Double value = entry.getValue();
            if(value >= first){
                third = second;
                rank[2] = rank[1];
                second = first;
                rank[1] = rank[0];
                first = value;
                rank[0] = key;
            }else if(value >=second){
                third = second;
                rank[2] = rank[1];
                second = value;
                rank[1] = key;
            }else if(value >= third){
                third = value;
                rank[2] = key;
            }
        }
        output(first, second, third);
    }
    public void output(double first,double second,double third){
        String content = "";
        content = content.concat(this.rank[0]).concat(",").concat(this.rank[1]).concat(",").concat(this.rank[2]).concat(",").concat(Integer.toString(this.start)).concat(",").concat(Integer.toString(this.end)).concat("\n");
        if(first % 1 == 0){
            int temp = (int) first;
            content = content.concat(Integer.toString(temp)).concat(",");
        }else{
            content = content.concat(Double.toString(first)).concat(",");
        }if(second % 1 == 0){
            int temp = (int) second;
            content = content.concat(Integer.toString(temp)).concat(",");
        }else{
            content = content.concat(Double.toString(second)).concat(",");
        }if(third % 1 == 0){
            int temp = (int) third;
            content = content.concat(Integer.toString(temp));
        }else{
            content = content.concat(Double.toString(third));
        }
        try{
            File file = new File("output.csv");
            if (!file.exists()) {
                file.createNewFile();
            }
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
                bw.write(content);
                bw.newLine();
            }
        }catch (IOException e) {
            e.printStackTrace();
        }
    }
}

class task2{
    String subject;
    int start = 0;
    int end = 0;
    double Ans = 0.0;
    public task2(String subject,int start,int end){
        this.subject = subject;
        this.start = start;
        this.end = end;
    }
    public void dataProcessing(){
        analyzeMode analyzeMode = new analyzeMode();
        analyzeMode.sorter();
        ArrayList<Double> list = analyzeMode.stock.get(this.subject);
        this.Ans = calculate(list, this.start, this.end);
    }
    public double calculate(ArrayList<Double> list,int start, int end){
        double avg = 0.0;
        double temp = 0.0;
        double n = end - start + 1.0;
        for (int i = start-1; i < end; i++) {//算平均
            temp = temp + list.get(i);
        }
        avg = temp/n;
        temp = 0.0;
        for (int i = start-1; i < end; i++) {
            temp = temp + (list.get(i) - avg)*(list.get(i) - avg);
        }
        temp = temp/(n-1.0);
        double ans = 0;
        if(root(temp) > 0){
            ans = (int) (root(temp) * 100 + 0.5) / 100.0;
        }else{
            ans = (int) (root(temp) * 100 - 0.5) / 100.0;
        }
        return ans;
    }
    public double root(double num){//阿阿阿阿阿阿阿阿阿阿阿阿阿
        return Math.sqrt(num);
    }
    public void output(){
        String content = "";
        content = content.concat(this.subject).concat(",").concat(Integer.toString(this.start)).concat(",").concat(Integer.toString(this.end)).concat("\n");
        if(this.Ans % 1 == 0){
            int temp = (int) this.Ans;
            content = content.concat(Integer.toString(temp));
        }else{
            content = content.concat(Double.toString(this.Ans));
        }
        try{
            File file = new File("output.csv");
            if (!file.exists()) {
                file.createNewFile();
            }
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
                bw.write(content);
                bw.newLine();
            }
        }catch (IOException e) {
            e.printStackTrace();
        }
    }
}

class task1{
    String subject;
    int start = 0;
    int end = 0;
    ArrayList<Double> avgs = new ArrayList<>();
    public task1(String subject,int start,int end){
        this.subject = subject;
        this.start = start;
        this.end = end;
    }
    public void dataProcessing(){
        analyzeMode analyzeMode = new analyzeMode();
        analyzeMode.sorter();
        ArrayList<Double> list = analyzeMode.stock.get(this.subject);
        for (int i = this.start-1; i < this.end-4; i++) {
            double ans = calculate(list.get(i), list.get(i+1), list.get(i+2), list.get(i+3), list.get(i+4));
            this.avgs.add(ans);
        }
    }
    public double calculate(double d1, double d2, double d3, double d4, double d5){
        double n = 5.0;
        double originAns = (d1 + d2 + d3 + d4 + d5)/n;
        double ans = 0;
        if(originAns > 0){
            ans = (int) (originAns * 100 + 0.5) / 100.0;
        }else{
            ans = (int) (originAns * 100 - 0.5) / 100.0;
        }
        return ans;
    }
    public void output(){//還沒避免.0
        String content = "";
        content = content.concat(this.subject).concat(",").concat(Integer.toString(this.start)).concat(",").concat(Integer.toString(this.end)).concat("\n");
        int index = 0;
        for (Double avg : this.avgs) {
            index += 1;
            if (avg.doubleValue() % 1 == 0){
                int temp = (int) avg.doubleValue();
                content = content.concat(Integer.toString(temp));
            }else{
                content = content.concat(Double.toString(avg));
            }
            if(index != avgs.size()){content = content.concat(",");}
        }
        try{
            File file = new File("output.csv");
            if (!file.exists()) {
                file.createNewFile();
            }
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
                bw.write(content);
                bw.newLine();
            }
        }catch (IOException e) {
            e.printStackTrace();
        }
    }
}

class task0 {
    String data = "";
    public void scanner(){
        try{
            this.data = Files.readString(Paths.get("data.csv"));
            File file = new File("output.csv");
            if (!file.exists()) {
                file.createNewFile();
            }
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
                    bw.write(data);
            }
        }catch (IOException e) {
            e.printStackTrace();
        }
    }
}

class webCrawler {   
    int title_num = 0; 
    String stockName = "";
    String stockPrice = "";
    public void catcher(){//得到天數、名稱、股價（格式正確的）
        try {
            Document doc = Jsoup.connect("https://pd2-hw3.netdb.csie.ncku.edu.tw").get();
            String title_str = doc.title().substring(3);
            this.title_num = Integer.parseInt(title_str);
            Elements Names = doc.select("th");
            int index = 0;
            for (Element name : Names) {
                index += 1;
                this.stockName = this.stockName.concat(name.text());
                if(index != Names.size()){this.stockName = this.stockName.concat(",");}
            }
            Elements Prices = doc.select("td");
            index = 0;
            for (Element price : Prices) {
                index += 1;
                this.stockPrice = this.stockPrice.concat(price.text());
                if(index != Prices.size()){this.stockPrice = this.stockPrice.concat(",");}
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public void writer(){
        try{
            File file = new File("data.csv");
            if (!file.exists()) {
                file.createNewFile();
                try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
                    bw.write(stockName);
                    for (int i = 0; i < 30; i++) {
                        bw.newLine();
                        bw.write("nothing");
                    }
                }
            }
            try {
                String data = Files.readString(Paths.get("data.csv"));
                String[] lines = data.split("\n");
                lines[this.title_num] = this.stockPrice;
                try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
                    for (int i = 0; i < 31; i++) {
                        bw.write(lines[i]);
                        if(i != 30){
                            bw.newLine();
                        }
                    }
                }
            }catch (IOException e) {
                e.printStackTrace();
            }

        }catch (IOException e) {
            e.printStackTrace();
        }
    }
}
