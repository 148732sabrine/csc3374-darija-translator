package darija;

import jakarta.security.auth.message.*;
import jakarta.security.auth.message.callback.PasswordValidationCallback;
import jakarta.security.auth.message.module.ServerAuthModule;
import jakarta.servlet.http.*;
import javax.security.auth.Subject;
import javax.security.auth.callback.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class BasicModule implements ServerAuthModule {
    private CallbackHandler handler;

    public void initialize(MessagePolicy request, MessagePolicy response, CallbackHandler handler, Map<String,Object> options) {
        this.handler = handler;
    }

    public Class<?>[] getSupportedMessageTypes() {
        return new Class<?>[]{HttpServletRequest.class, HttpServletResponse.class};
    }

    public AuthStatus validateRequest(MessageInfo info, Subject client, Subject service) throws AuthException {
        HttpServletRequest request = (HttpServletRequest) info.getRequestMessage();
        HttpServletResponse response = (HttpServletResponse) info.getResponseMessage();
        String header = request.getHeader("Authorization");
        try {
            if (header != null && header.regionMatches(true, 0, "Basic ", 0, 6)) {
                String pair = new String(Base64.getDecoder().decode(header.substring(6)), StandardCharsets.UTF_8);
                int split = pair.indexOf(':');
                if (split > 0) {
                    var check = new PasswordValidationCallback(client, pair.substring(0, split), pair.substring(split+1).toCharArray());
                    try {
                        handler.handle(new Callback[]{check});
                        if (check.getResult()) return AuthStatus.SUCCESS;
                    } finally { check.clearPassword(); }
                }
            }
        } catch (IllegalArgumentException malformed) {
            // An invalid Base64 value is an invalid credential.
        } catch (Exception ex) { throw new AuthException(ex); }
        response.setHeader("WWW-Authenticate", "Basic realm=\"Darija\", charset=\"UTF-8\"");
        response.setStatus(401);
        return AuthStatus.SEND_FAILURE;
    }

    public AuthStatus secureResponse(MessageInfo info, Subject service) { return AuthStatus.SEND_SUCCESS; }
    public void cleanSubject(MessageInfo info, Subject subject) { }
}
