import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class RegExp {
    
    public static int palindrome(String line){//回文
        int length = line.length();
        char[] chars = line.toCharArray();
        for (int i = 0; i < length; i++) {
            if (chars[i] != chars[length-1-i]) return 0;
        }
        return 1;
    }

    public static void print(int result, int times){
        if (times == 1) {//times 1 = 換行
            if (result == 1) {//result 1 = y
                System.out.println("Y");
            }else{
                System.out.println("N");
            }
        }else{
            if (result == 1) {//result 1 = y
                System.out.print("Y,");
            }else{
                System.out.print("N,");
            }
        }
    }

    public static int str1_show(String line, String str1){//str1
        int line_length = line.length();
        int str1_length = str1.length();
        char[] line_chars = line.toCharArray();
        char[] str1_chars = str1.toCharArray();
        if(line_length < str1_length){return 0;}
        for (int i = 0; i < (line_length - str1_length +1); i++) {
            if (line_chars[i] == str1_chars[0]) {
                int find = 1;
                for (int j = 1; j < str1_length; j++) {
                    if(line_chars[i+j] != str1_chars[j]){find = 0;break;}
                }
                if(find == 1){return 1;}
            }
        }
        return 0;
    }

    public static int str2_times(String line, String str2, int time){//str1
        int times = 0;
        int line_length = line.length();
        int str2_length = str2.length();
        char[] line_chars = line.toCharArray();
        char[] str2_chars = str2.toCharArray();
        if(line_length < str2_length){return 0;}
        for (int i = 0; i < (line_length - str2_length +1); i++) {
            if (line_chars[i] == str2_chars[0]) {
                int find = 1;
                for (int j = 1; j < str2_length; j++) {
                    if(line_chars[i+j] != str2_chars[j]){find = 0;break;}
                }
                if(find == 1){times += 1;}
            }
        }
        if(times < time){return 0;}
        else{return 1;}
    }

    public static int am_b2m(String line){
        int num_a = 0, num_b = 0, temp = 0;
        int line_length = line.length();
        char[] chars = line.toCharArray();
        for (int i = 0; i < line_length; i++) {
            int j = i;
            num_a = 0;
            num_b = 0;
            while(chars[j] == 'a'){
                num_a += 1;
                j += 1;
                if(j >= line_length){break;}
            }if(j >= line_length){break;}
            for (int i2 = j; i2 < line_length; i2++) {
                temp = 0;
                int j2 = i2;
                while(chars[j2] == 'b'){
                    temp += 1;
                    j2 += 1;
                    if(j2 >= line_length){break;}
                } 
                if(temp > num_b){num_b = temp;}
            }
            // System.out.println("a:"+num_a+"b:"+num_b);
            num_b -= (num_b%2);
            if((num_b/2) > 0 && num_a > 0){
                if( (num_b/2) >= num_a ){return 1;}
            }   
        }
        return 0;
    }

    public static void main(String[] args) {
        String str1 = args[1];
        str1 = str1.toLowerCase();
        String str2 = args[2];
        str2 = str2.toLowerCase();
        int s2Count = Integer.parseInt(args[3]);

        //For your testing of input correctness
        // System.out.println("The input file:"+args[0]);
        // System.out.println("str1="+str1);
        // System.out.println("str2="+str2);
        // System.out.println("num of repeated requests of str2 = "+s2Count);
        // System.out.println("***********");

        try {
            BufferedReader reader = new BufferedReader(new FileReader(args[0]));
            String line;
            while ((line = reader.readLine()) != null) {//讀一行
                line = line.toLowerCase();
                // System.out.println(line);
                print(palindrome(line), 0);
                print(str1_show(line, str1), 0);
                print(str2_times(line, str2, s2Count), 0);
                print(am_b2m(line),1);
                // System.out.println("~~~~~~~~~~~~");
            }
            reader.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}