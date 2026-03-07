import java.util.List;

public class TestSplit {
    public static void main(String[] args) {
        String content = "打开浏览器访问登录页面。输入用户名admin。输入密码123456。点击登录按钮。验证跳转到首页。检查用户信息显示正确。";

        String[] sentences = content.split("。");

        System.out.println("Total sentences: " + sentences.length);
        for (int i = 0; i < sentences.length; i++) {
            System.out.println("Sentence " + (i+1) + ": [" + sentences[i].trim() + "]");
        }
    }
}