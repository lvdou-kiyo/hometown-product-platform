package com.xinxiang.market.service;

import com.xinxiang.market.common.api.ResultCode;
import com.xinxiang.market.common.exception.BusinessException;
import com.xinxiang.market.domain.vo.CaptchaVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class CaptchaService {
    private static final String CHARACTERS = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final int WIDTH = 120;
    private static final int HEIGHT = 42;
    private static final long TTL_MILLIS = 2 * 60 * 1000L;

    private final SecureRandom random = new SecureRandom();
    private final Map<String, CaptchaEntry> captchaStore = new ConcurrentHashMap<>();
    private final ObjectProvider<StringRedisTemplate> redisProvider;

    @Value("${app.captcha.redis-enabled:false}")
    private boolean redisEnabled;

    public CaptchaVO generate() {
        long now = System.currentTimeMillis();
        captchaStore.entrySet().removeIf(entry -> entry.getValue().expiresAt < now);

        String code = randomCode();
        String key = UUID.randomUUID().toString().replace("-", "");
        storeCaptcha(key, code, now + TTL_MILLIS);

        try {
            return new CaptchaVO(key, drawImage(code), TTL_MILLIS / 1000);
        } catch (IOException ex) {
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "验证码生成失败");
        }
    }

    public void validate(String key, String code) {
        CaptchaEntry entry = readAndRemoveCaptcha(key);
        if (entry == null || entry.expiresAt < System.currentTimeMillis()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "验证码已过期，请刷新");
        }
        if (code == null || !entry.code.equalsIgnoreCase(code.trim())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "验证码错误");
        }
    }

    private void storeCaptcha(String key, String code, long expiresAt) {
        if (redisEnabled) {
            try {
                StringRedisTemplate redis = redisProvider.getIfAvailable();
                if (redis != null) {
                    redis.opsForValue().set(redisKey(key), code, TTL_MILLIS, TimeUnit.MILLISECONDS);
                    return;
                }
            } catch (RuntimeException ex) {
                log.warn("Redis captcha store unavailable, using local fallback: {}", ex.getMessage());
            }
        }
        captchaStore.put(key, new CaptchaEntry(code, expiresAt));
    }

    private CaptchaEntry readAndRemoveCaptcha(String key) {
        if (redisEnabled) {
            try {
                StringRedisTemplate redis = redisProvider.getIfAvailable();
                if (redis != null) {
                    String code = redis.opsForValue().get(redisKey(key));
                    redis.delete(redisKey(key));
                    if (code != null) {
                        return new CaptchaEntry(code, Long.MAX_VALUE);
                    }
                }
            } catch (RuntimeException ex) {
                log.warn("Redis captcha read failed, using local fallback: {}", ex.getMessage());
            }
        }
        return captchaStore.remove(key);
    }

    private String redisKey(String key) {
        return "market:captcha:" + key;
    }

    private String randomCode() {
        StringBuilder builder = new StringBuilder(4);
        for (int i = 0; i < 4; i++) {
            builder.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        return builder.toString();
    }

    private String drawImage(String code) throws IOException {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setColor(new Color(244, 248, 255));
            graphics.fillRect(0, 0, WIDTH, HEIGHT);

            for (int i = 0; i < 7; i++) {
                graphics.setColor(randomColor(145, 210));
                graphics.setStroke(new BasicStroke(1.2f));
                graphics.drawLine(random.nextInt(WIDTH), random.nextInt(HEIGHT),
                        random.nextInt(WIDTH), random.nextInt(HEIGHT));
            }

            Font font = new Font(Font.SANS_SERIF, Font.BOLD, 28);
            graphics.setFont(font);
            for (int i = 0; i < code.length(); i++) {
                graphics.setColor(randomColor(20, 95));
                int x = 12 + i * 27 + random.nextInt(4);
                int y = 31 + random.nextInt(5);
                graphics.drawString(String.valueOf(code.charAt(i)), x, y);
            }
        } finally {
            graphics.dispose();
        }

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(image, "png", output);
        return "data:image/png;base64," + Base64.getEncoder().encodeToString(output.toByteArray());
    }

    private Color randomColor(int min, int max) {
        int range = max - min;
        return new Color(min + random.nextInt(range),
                min + random.nextInt(range),
                min + random.nextInt(range));
    }

    private static final class CaptchaEntry {
        private final String code;
        private final long expiresAt;

        private CaptchaEntry(String code, long expiresAt) {
            this.code = code;
            this.expiresAt = expiresAt;
        }
    }
}
