package cn.lenmotion.donutapi;

import cn.dev33.satoken.secure.SaSecureUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import java.util.List;

/**
 * @author lenmotion
 */
@Slf4j
public class PasswordTests {

    @Test
    public void testPassword() {
        List<String> rawPasswords = List.of(
                "123qwe",
                "123qwe",
                "123qwe",
                "123qwe"
        );
        List<String> salts = List.of(
                "forum_anna",
                "forum_bob",
                "forum_cici",
                "forum_ella"
        );


        for (String rawPassword : rawPasswords) {
            for (String salt : salts) {
                String sha256Password = SaSecureUtil.sha256BySalt(rawPassword, salt);
                log.info("rawPasswordLength: {}, salt: {}, sha256BySalt: {}", rawPassword.length(), salt, sha256Password);
            }
        }
    }

}
