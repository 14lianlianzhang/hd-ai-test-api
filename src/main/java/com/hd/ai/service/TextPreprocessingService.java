package com.hd.ai.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 文本预处理服务
 * 将测试用例步骤描述拆分为独立的语义句子
 */
@Service
@Slf4j
public class TextPreprocessingService {

    /**
     * 将文本拆分为句子列表
     *
     * @param content 测试用例步骤内容
     * @return 句子列表
     */
    public List<String> splitIntoSentences(String content) {
        List<String> sentences = new ArrayList<>();

        if (content == null || content.isBlank()) {
            return sentences;
        }

        // 1. 首先按换行符分割
        String[] lines = content.split("\n");

        for (String line : lines) {
            line = line.trim();

            // 跳过空行和纯标点
            if (line.isEmpty() || isOnlyPunctuation(line)) {
                continue;
            }

            // 2. 如果一行中有多个句子（用句号、问号、感叹号分割），继续拆分
            List<String> lineSentences = splitLineIntoSentences(line);
            sentences.addAll(lineSentences);
        }

        // 3. 过滤掉空句子
        sentences = sentences.stream()
            .filter(s -> !s.trim().isEmpty())
            .map(String::trim)
            .collect(Collectors.toList());

        log.info("Split content into {} sentences", sentences.size());
        for (int i = 0; i < sentences.size(); i++) {
            log.info("Sentence {}: {}", i+1, sentences.get(i));
        }

        return sentences;
    }

    /**
     * 将一行文本拆分为多个句子
     */
    private List<String> splitLineIntoSentences(String line) {
        List<String> sentences = new ArrayList<>();

        // 按照中文和英文的句子结束符号分割
        // 匹配：句号、问号、感叹号（中文和英文）
        Pattern sentencePattern = Pattern.compile(".*?[。！？.!?](?=\\s|$|[a-zA-Z]|$)");
        Matcher matcher = sentencePattern.matcher(line);

        int lastIndex = 0;
        while (matcher.find()) {
            String sentence = matcher.group().trim();
            if (!sentence.isEmpty()) {
                sentences.add(sentence);
            }
            lastIndex = matcher.end();
        }

        // 如果还有剩余内容（没有以句子结束符号结尾），也添加
        if (lastIndex < line.length()) {
            String remaining = line.substring(lastIndex).trim();
            if (!remaining.isEmpty()) {
                sentences.add(remaining);
            }
        }

        // 如果没有匹配到任何句子结束符，整行作为一个句子
        if (sentences.isEmpty()) {
            sentences.add(line);
        }

        return sentences;
    }

    /**
     * 判断是否只包含标点符号
     */
    private boolean isOnlyPunctuation(String str) {
        if (str == null || str.isEmpty()) {
            return true;
        }

        // 匹配中英文标点、数字、空格
        Pattern pattern = Pattern.compile("^[\\s\\p{Punct}\\d]+$");
        Matcher matcher = pattern.matcher(str);
        return matcher.matches();
    }

    /**
     * 为句子添加上下文信息
     * 如果句子缺乏主语，可以与上一句合并
     *
     * @param sentences 句子列表
     * @return 带上下文的句子列表
     */
    public List<String> addContextToSentences(List<String> sentences) {
        List<String> contextualized = new ArrayList<>();

        for (int i = 0; i < sentences.size(); i++) {
            String current = sentences.get(i);

            // 简单的上下文策略：如果当前句子以动词开头（中英文），可能与前一句有关联
            if (i > 0 && startsWithVerb(current)) {
                // 可以选择合并或添加前文引用
                // 这里暂时保持原样，后续可以根据需要调整
                contextualized.add(current);
            } else {
                contextualized.add(current);
            }
        }

        return contextualized;
    }

    /**
     * 判断句子是否以动词开头（简化版）
     */
    private boolean startsWithVerb(String sentence) {
        if (sentence == null || sentence.isEmpty()) {
            return false;
        }

        // 常见中文动词开头
        String[] chineseVerbs = {"点击", "输入", "选择", "打开", "关闭", "检查", "验证", "确认",
            "进入", "返回", "提交", "刷新", "等待", "断开", "连接", "上传", "下载"};

        String firstWord = sentence.split("\\s+")[0];
        for (String verb : chineseVerbs) {
            if (firstWord.startsWith(verb)) {
                return true;
            }
        }

        // 英文动词开头（常见）
        String[] englishVerbs = {"Click", "Input", "Select", "Open", "Close", "Check", "Verify",
            "Enter", "Return", "Submit", "Refresh", "Wait", "Disconnect", "Connect", "Upload", "Download"};

        for (String verb : englishVerbs) {
            if (firstWord.equalsIgnoreCase(verb)) {
                return true;
            }
        }

        return false;
    }
}