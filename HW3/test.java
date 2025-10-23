public class test {
    public static void main(String[] args) {
        double number = 10.5; // 您的 double 變數

// 使用取模運算符判斷小數部分是否為 0
if (number % 1 == 0) {
    System.out.println("小數部分為 0");
} else {
    System.out.println("小數部分不為 0");
    System.out.println(number % 1);
}int num = (int) number;
System.out.println(num);

    }
}
