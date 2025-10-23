class Phrser{
    public void sort(String mermaidCode, Map<String, ArrayList<String>> Map, ArrayList<String> Order){
        String[] parts = mermaidCode.split("\n");
        int challenge_mode = 0;
        String mode_class = "";
        for (String sentence : parts) {
            if(sentence.equals("classDiagram")){continue;}//第一行
            if(sentence.trim().equals("")){continue;}//空行
            String[] words = sentence.trim().split("[\\s\\t]+");
            // for (String string : words) {
            //     System.out.println(string);
            // }
            if(challenge_mode == 0){
                if(words[0].equals("class")){//class 加分要再改
                    ArrayList<String> list = new ArrayList<>();
                    if(!Map.containsKey(words[1])){//如果沒有
                        Map.put(words[1], list);
                        Order.add(words[1]);
                    }
                    if(sentence.indexOf('{') != -1){//進入mode
                        challenge_mode = 1;
                        mode_class = words[1];
                    }
                }else{
                    ArrayList<String> list = Map.get(words[0]);
                    String temp = "";
                    for (int i = 2; i < words.length-1; i++) {
                        temp = temp.concat(words[i]);
                        if(i == words.length-2){
                            list.add(temp);
                            list.add(words[words.length-1]);
                        }
                        temp = temp.concat(" ");
                    }
                }
            }else if(words[0].equals("}")){// } mode結束
                challenge_mode = 0;
                mode_class = "";
            }else{//mode內
                ArrayList<String> list = Map.get(mode_class);
                String temp = "";
                for (int i = 0; i < words.length-1; i++) {
                    temp = temp.concat(words[i]);
                    if(i == words.length-2){
                        list.add(temp);
                        list.add(words[words.length-1]);
                    }
                    temp = temp.concat(" ");
                }
            }
        }
        // for (Map.Entry<String, ArrayList<String>> entry : Map.entrySet()) {
        //     String key = entry.getKey();
        //     ArrayList<String> value = entry.getValue();

        //     // 打印鍵
        //     System.out.println("Key: " + key);

        //     // 打印值中的每個元素
        //     System.out.println("Values:");
        //     for (String item : value) {
        //         System.out.println(item);
        //     }
        // }
    }
}

class Transformer{
    public void transform(Map<String, ArrayList<String>> Map, Map<String, String> Print){
        // String Content = "";
        for (Map.Entry<String, ArrayList<String>> entry : Map.entrySet()) {//所有class
            String key = entry.getKey();
            String Content = "";
            Content = Content.concat("public class ").concat(key).concat(" {\n");//一個class
            ArrayList<String> value = entry.getValue();
            int length = value.size();
            for (int i = 0; i < length; i++) {
                // System.out.println(i);
                if(i%2 ==0){
                    Content = even(value.get(i), value.get(i+1), Content);
                }
            }
            Content = Content.concat("}");//先預設會換行
            Print.put(key, Content);
        }
        // for (Map.Entry<String, String> entry : Print.entrySet()) {
        //     String key = entry.getKey();
        //     String value = entry.getValue();
        //     System.out.println("Key: " + key + ", Value: \n" + value);
        // }
        // System.out.println(Content);
    }
    public String even(String type,String value, String Content){
        char operator = type.charAt(0);
        if(operator == '+'){Content = Content.concat("    public ");}
        else if(operator == '-'){Content = Content.concat("    private ");}
        type = type.substring(1);
        if(type.indexOf('(') == -1){//變數宣告
            Content = Content.concat(type).concat(" ").concat(value).concat(";\n");
        }else if(type.indexOf("get") == 0){//get
            String variable = type.substring(3,type.indexOf('('));
            variable = lowerCase(variable);
            Content = Content.concat(value).concat(" ").concat(type).concat(" {\n        return ").concat(variable).concat(";\n    }\n");
        }else if(type.indexOf("set") == 0){//set
            String variable = type.substring(3,type.indexOf('('));
            variable = lowerCase(variable);
            Content = Content.concat(value).concat(" ").concat(type).concat(" {\n        this.").concat(variable).concat(" = ").concat(variable).concat(";\n    }\n");
        }else{
            Content = Content.concat(value).concat(" ").concat(type);
            if(value.equals("int")){Content = Content.concat(" {return 0;}\n");}
            else if(value.equals("boolean")){Content = Content.concat(" {return false;}\n");}
            else if(value.equals("String")){Content = Content.concat(" {return \"\";}\n");}
            else if(value.equals("void")){Content = Content.concat(" {;}\n");}
        }
        return Content;
    }
    public String lowerCase(String variable){
        String FirstChar = variable.substring(0, 1).toLowerCase();
        String Rest = variable.substring(1);
        return FirstChar.concat(Rest);
    }
}

class Write_to_file{
    public void write(ArrayList<String> Order,Map<String, String> Print){
        //寫入文件
        try {
            for (String item : Order) {
                String output = item.concat(".java");
                String content = Print.get(item);
                File file = new File(output);
                if (!file.exists()) {
                    file.createNewFile();
                }
                try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
                    bw.write(content);
                }
                // System.out.println("Java class has been generated: " + output);
            } 
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}