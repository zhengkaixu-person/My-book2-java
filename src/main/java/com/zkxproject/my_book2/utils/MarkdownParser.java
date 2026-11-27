package com.zkxproject.my_book2.utils;

import org.commonmark.node.*;
import org.commonmark.parser.Parser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;


@Component
public class MarkdownParser {

    private final Parser parser = Parser.builder().build();
    private final JsonMapper jsonMapper;

    public MarkdownParser(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }
    // 节点解析
    public Node parse(String markdownText) {
        return parser.parse(markdownText);
    }

    // 将生成节点树转换成tiptap
    public ObjectNode toTiptap(Node node) {
        ObjectNode result = jsonMapper.createObjectNode();

        // 原始HTML按普通文字保留，不作为可执行HTML导入编辑器。
        if (node instanceof HtmlInline html) {
            result.put("type", "text");
            result.put("text", html.getLiteral());
            return result;
        }
        // 多行HTML对应块级节点，放入段落，保持Tiptap文档结构合法。
        if (node instanceof HtmlBlock html) {
            result.put("type", "paragraph");
            if (!html.getLiteral().isEmpty()) {
                result.putArray("content").addObject()
                        .put("type", "text")
                        .put("text", html.getLiteral());
            }
            return result;
        }

        if (node instanceof Code code) {
            result.put("type", "text");
            result.put("text", code.getLiteral());

            result.putArray("marks")
                    .addObject()
                    .put("type", "code");

            return result;
        }
        if (node instanceof Text text) {
            result.put("type", "text");
            result.put("text", text.getLiteral());
            return result;
        }

        if (node instanceof SoftLineBreak) {
            result.put("type", "text");
            result.put("text", " ");
            return result;
        }

        if (node instanceof HardLineBreak) {
            result.put("type", "hardBreak");
            return result;
        }

        if (node instanceof Document) {
            result.put("type", "doc");

        } else if (node instanceof Heading heading) {
            result.put("type", "heading");
            result.putObject("attrs")
                    .put("level", heading.getLevel());

        } else if (node instanceof Paragraph) {
            result.put("type", "paragraph");

        } else if (node instanceof BulletList) {
            result.put("type", "bulletList");

        } else if (node instanceof OrderedList list) {
            result.put("type", "orderedList");
            result.putObject("attrs")
                    .put("start", list.getStartNumber());

        } else if (node instanceof ListItem) {
            result.put("type", "listItem");

        } else if (node instanceof BlockQuote) {
            result.put("type", "blockquote");

        }  else if (node instanceof FencedCodeBlock code) {
            return createCodeBlock(code.getLiteral(), code.getInfo());

        } else if (node instanceof IndentedCodeBlock code) {
            return createCodeBlock(code.getLiteral(), null);

        }
        else {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "暂不支持此Markdown节点："
                    + node.getClass().getSimpleName());
        }

        // 依次转换当前节点的所有子节点
        ArrayNode content = result.putArray("content");

        Node child = node.getFirstChild();

        while (child != null) {
            appendNode(content, child);
            child = child.getNext();
        }
        // 空文件对应一份包含空段落的文档
        if (node instanceof Document && content.isEmpty()) {
            content.addObject().put("type", "paragraph");
        }

        return result;
    }
    // 将节点加入结果；加粗和斜体需要展开为带mark的文字
    private void appendNode(ArrayNode output, Node source) {
        if (source instanceof Text text
                && text.getLiteral().isEmpty()) {
            return;
        }
        String markType = null;

        if (source instanceof StrongEmphasis) {
            markType = "bold";
        } else if (source instanceof Emphasis) {
            markType = "italic";
        }

        if (markType != null) {
            ArrayNode children = jsonMapper.createArrayNode();

            Node child = source.getFirstChild();

            while (child != null) {
                appendNode(children, child);
                child = child.getNext();
            }

            for (JsonNode childNode : children) {
                addMark(childNode, markType);
                output.add(childNode);
            }

            return;
        }

        // 引用链接的定义不需要单独显示
        if (source instanceof LinkReferenceDefinition) {
            return;
        }
        if (source instanceof Link link) {
            ArrayNode children = jsonMapper.createArrayNode();

            Node child = source.getFirstChild();

            while (child != null) {
                appendNode(children, child);
                child = child.getNext();
            }

            for (JsonNode childNode : children) {
                if (isAllowedLink(link.getDestination())) {
                    addLinkMark(childNode, link.getDestination());
                }

                // 不安全链接只保留文字
                output.add(childNode);
            }

            return;
        }
        output.add(toTiptap(source));
    }
    // 给文字添加格式，同时支持加粗里嵌套斜体等情况
    private void addMark(JsonNode node, String markType) {

        if ("text".equals(node.path("type").asText())) {
            ObjectNode textNode = (ObjectNode) node;

            ArrayNode marks;

            if (textNode.has("marks")) {
                marks = (ArrayNode) textNode.get("marks");
            } else {
                marks = textNode.putArray("marks");
            }

            for (JsonNode mark : marks) {
                String existingType = mark.path("type").asText();

                // 行内代码默认不叠加其他格式，也不重复添加相同格式
                if ("code".equals(existingType)
                    || markType.equals(existingType)) {
                    return;
                }
            }

            marks.addObject().put("type", markType);
            return;
        }

        JsonNode children = node.get("content");

        if (children != null && children.isArray()) {
            for (JsonNode child : children) {
                addMark(child, markType);
            }
        }
    }
    private ObjectNode createCodeBlock(String code, String info) {
        ObjectNode result = jsonMapper.createObjectNode();
        result.put("type", "codeBlock");

        // 例如 ```java 后面的 java
        if (info != null && !info.isBlank()) {
            String language = info.strip().split("\\s+", 2)[0];

            result.putObject("attrs")
                    .put("language", language);
        }

        // 空代码块不创建空text节点，Tiptap不允许空text
        if (code != null && !code.isEmpty()) {
            result.putArray("content")
                    .addObject()
                    .put("type", "text")
                    .put("text", code);
        }

        return result;
    }
    private void addLinkMark(JsonNode node, String href) {
        if ("text".equals(node.path("type").asText())) {

            // 复用你已经写好的方法，添加link标记
            addMark(node, "link");

            JsonNode marks = node.get("marks");

            if (marks != null) {
                for (JsonNode mark : marks) {
                    if ("link".equals(mark.path("type").asText())) {
                        ((ObjectNode) mark).putObject("attrs")
                                .put("href", href)
                                .put("target", "_blank")
                                .put("rel", "noopener noreferrer");
                    }
                }
            }

            return;
        }

        JsonNode children = node.get("content");

        if (children != null && children.isArray()) {
            for (JsonNode child : children) {
                addLinkMark(child, href);
            }
        }
    }
    private boolean isAllowedLink(String href) {
        if (href == null || href.isBlank()) {
            return false;
        }

        for (int i = 0; i < href.length(); i++) {
            if (Character.isISOControl(href.charAt(i))) {
                return false;
            }
        }

        try {
            java.net.URI uri = java.net.URI.create(href);
            String scheme = uri.getScheme();

            // 允许相对链接，拒绝协议相对地址和反斜线
            if (scheme == null) {
                return !href.startsWith("//") && !href.contains("\\");
            }

            return "http".equalsIgnoreCase(scheme)
                   || "https".equalsIgnoreCase(scheme)
                   || "mailto".equalsIgnoreCase(scheme);

        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
