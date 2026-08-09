package s4i.pto.model;

import net.minecraft.resources.Identifier;

public class Constants {
    public static final String MOD_ID = "projectile-trajectory-overlay";

    // packet identifiers
    public static final Identifier AUTH_REQUEST_S2C = Identifier.fromNamespaceAndPath(MOD_ID,"packet_auth_request_s2c");
    public static final Identifier AUTH_RESPONSE_C2S = Identifier.fromNamespaceAndPath(MOD_ID,"packet_auth_response_c2s");
    public static final Identifier S4I_PTO_STATUS_S2C = Identifier.fromNamespaceAndPath(MOD_ID, "packet_s4i_pto_status_s2c");

    public static final int MAXIMUM_ALLOWED_CLIENT_ERRORS = 0;
}
