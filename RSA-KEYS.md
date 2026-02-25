# RSA Key Pair — Auth Service & Employee Service

## How Keys Were Generated

A one-time RSA 2048-bit key pair was generated using the following Java program:

```java
import java.security.*;
import java.security.spec.*;
import java.util.Base64;

public class GenKeys {
    public static void main(String[] args) throws Exception {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);                          // 2048-bit = industry standard
        KeyPair pair = keyGen.generateKeyPair();

        // Raw Base64 (no PEM headers) for easy use in application.yml
        String privateKey = Base64.getEncoder().encodeToString(pair.getPrivate().getEncoded());
        String publicKey  = Base64.getEncoder().encodeToString(pair.getPublic().getEncoded());

        System.out.println("PRIVATE_KEY=" + privateKey);
        System.out.println("PUBLIC_KEY="  + publicKey);
    }
}
```

Run once:
```
javac GenKeys.java
java GenKeys
```

---

## Generated Key Pair (Generated: 2026-02-25)

> ⚠️ These keys are for DEVELOPMENT only.
> In PRODUCTION, generate new keys and store them in a secrets manager (e.g. HashiCorp Vault, AWS Secrets Manager).

### PRIVATE KEY (Auth Service ONLY — NEVER share this)
```
MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQCmEMGCoJmr1BbbjUH3yaQHjLNG8Pz7ghsg0pPZciWUJyz4hmY7abNKjZtUZ5x9Gfb291JLz4QKBCYAna4VVGZdB7eN69KaR2o/52CFkn51xUEU9j1diZBEetZjjWgRBVtYtcUhDTEWORpTy29fcewqmoOqjPkgHaxpKIaFUSS0d9iwvHJHSHR6GkVRjh1gQWK81EQoX3zybMfLsqhB/iNvPYHNxC4GeZPuawwhaK8XHAJNLSTuORtZ3mbXCsuX2vUvnqO4HeQcdm9OsN0TWNVqCfLqbUlm5VEWqfmbjZSjP0JwMbaAKkBfiTKYuV2VGmjo4Mf7iv/xsIgp2pEw0ZbTAgMBAAECggEAHO5XYCQNkZ9p+gbygrI45u3Ov+G1GTYR9tZo1p2pyVVH4uY7QkeIakkgUgSZATx4R49P4ZA+Dyao3juaO/IPwU5aXpnCf4lIi+iJ6staR7c9PuMlTrnsDdoepopYonp97wb/2GG9dwMswIN1HDozLDruDFTyA/PXeRyLzwcTb3MXUUqLWYUtfweAGiO6MyGavdPIxqTgO0Nt2ok+2kNHYkXzyXzssUKeHiCXCpaqr1KyyxqqFUvmj2m/VIh/lXRpNI1KbnjjjCSNxgokYulXtLNOQ1blxXo7eFCXRScZ3WBN1BmJuSGyeH2l4o0Ta8/CP31rbp1YfyNuiG3P+/2peQKBgQC3W0p2FI4bujVljxi8w3AZR0sExVM2iMa+R4f4HC+AFqGpHJluP9tArXu6hRgPwaJa5fD74QpFXS8XSVJv/cx9WvAhwQvidY0woTGf8pbMgdmad8Qqjk2OzigiPEL1K0s7AlwNDFJPXYMrAaO+6VLRbUEKpEtvyobYv198lh5MuwKBgQDn27tm4/W1M27pEpvYb/p9Xe/KgQt4fQ0NF+PZYYwCNhU/XMoQB78hhEvWlv8OqHAtmghIk8rIPEnQOb5RwnulpoEU5mSBuWJkKizF+kywJk7XAQjyzShblzefnXskpJRzrAvy6dnPtRpp7WixYmxHJsmi56NQmVX5uYJ1jIyIyQKBgETdLpwmoDDdwMxB8EKFDIcR9aT3D4e92xb/+ps+ysBKv7CqIx37Mbea8ItfDWhtizKkhduz642dr+AJE8MoCTNTgjjLLlGBYOPQxriR/f0VD8sqDC0HgS2PVBd3lpZKCllBS51C8W8Jaggu93buXsJ1TCZZClQUNo0VYyGBqCOdAoGBAMBFJEv3oEtqYoAfMWOzwIpz+qT4jFWXhdokxIsA7ITs6oPH47yVX/dgaS+DufEi1xvJzzK4dIHGFQP6zouodrbws7xsLk6xOBmOK+DlZvDwY5LCRfRrExuY88SGaJcDcCPYOXRwXnJzYXsUKCxpTRdX4AAajQEKlxRmtPvb2LKZAoGBAIfAoww01JP1gOFZhACv1os5x0BrXnJzh2tFyREpklgbMLFa9g2f81i8MNkw4d3nEXJay/Yt94oSLPERkL7exwaU0Wo3dlUzTwy6ufZx3MjPJOEt/uBhOY6mNiBS2jAeoIysdWAP5D7OwIttPUyE04Uf+Tqe6uHjBrHWx0VTFfdP
```

### PUBLIC KEY (Both Auth Service AND Employee Service)
```
MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAphDBgqCZq9QW241B98mkB4yzRvD8+4IbINKT2XIllCcs+IZmO2mzSo2bVGecfRn29vdSS8+ECgQmAJ2uFVRmXQe3jevSmkdqP+dghZJ+dcVBFPY9XYmQRHrWY41oEQVbWLXFIQ0xFjkaU8tvX3HsKpqDqoz5IB2saSiGhVEktHfYsLxyR0h0ehpFUY4dYEFivNREKF988mzHy7KoQf4jbz2BzcQuBnmT7msMIWivFxwCTS0k7jkbWd5m1wrLl9r1L56juB3kHHZvTrDdE1jVagny6m1JZuVRFqn5m42Uoz9CcDG2gCpAX4kymLldlRpo6ODH+4r/8bCIKdqRMNGW0wIDAQAB
```

---

## Where Each Key Goes

### Auth Service — `application.yml`
```yaml
jwt:
  private-key: MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQCmEMGCoJmr1BbbjUH3yaQHjLNG8Pz7ghsg0pPZciWUJyz4hmY7abNKjZtUZ5x9Gfb291JLz4QKBCYAna4VVGZdB7eN69KaR2o/52CFkn51xUEU9j1diZBEetZjjWgRBVtYtcUhDTEWORpTy29fcewqmoOqjPkgHaxpKIaFUSS0d9iwvHJHSHR6GkVRjh1gQWK81EQoX3zybMfLsqhB/iNvPYHNxC4GeZPuawwhaK8XHAJNLSTuORtZ3mbXCsuX2vUvnqO4HeQcdm9OsN0TWNVqCfLqbUlm5VEWqfmbjZSjP0JwMbaAKkBfiTKYuV2VGmjo4Mf7iv/xsIgp2pEw0ZbTAgMBAAECggEAHO5XYCQNkZ9p+gbygrI45u3Ov+G1GTYR9tZo1p2pyVVH4uY7QkeIakkgUgSZATx4R49P4ZA+Dyao3juaO/IPwU5aXpnCf4lIi+iJ6staR7c9PuMlTrnsDdoepopYonp97wb/2GG9dwMswIN1HDozLDruDFTyA/PXeRyLzwcTb3MXUUqLWYUtfweAGiO6MyGavdPIxqTgO0Nt2ok+2kNHYkXzyXzssUKeHiCXCpaqr1KyyxqqFUvmj2m/VIh/lXRpNI1KbnjjjCSNxgokYulXtLNOQ1blxXo7eFCXRScZ3WBN1BmJuSGyeH2l4o0Ta8/CP31rbp1YfyNuiG3P+/2peQKBgQC3W0p2FI4bujVljxi8w3AZR0sExVM2iMa+R4f4HC+AFqGpHJluP9tArXu6hRgPwaJa5fD74QpFXS8XSVJv/cx9WvAhwQvidY0woTGf8pbMgdmad8Qqjk2OzigiPEL1K0s7AlwNDFJPXYMrAaO+6VLRbUEKpEtvyobYv198lh5MuwKBgQDn27tm4/W1M27pEpvYb/p9Xe/KgQt4fQ0NF+PZYYwCNhU/XMoQB78hhEvWlv8OqHAtmghIk8rIPEnQOb5RwnulpoEU5mSBuWJkKizF+kywJk7XAQjyzShblzefnXskpJRzrAvy6dnPtRpp7WixYmxHJsmi56NQmVX5uYJ1jIyIyQKBgETdLpwmoDDdwMxB8EKFDIcR9aT3D4e92xb/+ps+ysBKv7CqIx37Mbea8ItfDWhtizKkhduz642dr+AJE8MoCTNTgjjLLlGBYOPQxriR/f0VD8sqDC0HgS2PVBd3lpZKCllBS51C8W8Jaggu93buXsJ1TCZZClQUNo0VYyGBqCOdAoGBAMBFJEv3oEtqYoAfMWOzwIpz+qT4jFWXhdokxIsA7ITs6oPH47yVX/dgaS+DufEi1xvJzzK4dIHGFQP6zouodrbws7xsLk6xOBmOK+DlZvDwY5LCRfRrExuY88SGaJcDcCPYOXRwXnJzYXsUKCxpTRdX4AAajQEKlxRmtPvb2LKZAoGBAIfAoww01JP1gOFZhACv1os5x0BrXnJzh2tFyREpklgbMLFa9g2f81i8MNkw4d3nEXJay/Yt94oSLPERkL7exwaU0Wo3dlUzTwy6ufZx3MjPJOEt/uBhOY6mNiBS2jAeoIysdWAP5D7OwIttPUyE04Uf+Tqe6uHjBrHWx0VTFfdP
  public-key: MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAphDBgqCZq9QW241B98mkB4yzRvD8+4IbINKT2XIllCcs+IZmO2mzSo2bVGecfRn29vdSS8+ECgQmAJ2uFVRmXQe3jevSmkdqP+dghZJ+dcVBFPY9XYmQRHrWY41oEQVbWLXFIQ0xFjkaU8tvX3HsKpqDqoz5IB2saSiGhVEktHfYsLxyR0h0ehpFUY4dYEFivNREKF988mzHy7KoQf4jbz2BzcQuBnmT7msMIWivFxwCTS0k7jkbWd5m1wrLl9r1L56juB3kHHZvTrDdE1jVagny6m1JZuVRFqn5m42Uoz9CcDG2gCpAX4kymLldlRpo6ODH+4r/8bCIKdqRMNGW0wIDAQAB
  expiration-ms: 3600000
  issuer: auth-service

server:
  port: 8082
```

### Employee Service — `application.yml`
```yaml
jwt:
  # NO private-key here — Employee Service NEVER signs tokens
  public-key: MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAphDBgqCZq9QW241B98mkB4yzRvD8+4IbINKT2XIllCcs+IZmO2mzSo2bVGecfRn29vdSS8+ECgQmAJ2uFVRmXQe3jevSmkdqP+dghZJ+dcVBFPY9XYmQRHrWY41oEQVbWLXFIQ0xFjkaU8tvX3HsKpqDqoz5IB2saSiGhVEktHfYsLxyR0h0ehpFUY4dYEFivNREKF988mzHy7KoQf4jbz2BzcQuBnmT7msMIWivFxwCTS0k7jkbWd5m1wrLl9r1L56juB3kHHZvTrDdE1jVagny6m1JZuVRFqn5m42Uoz9CcDG2gCpAX4kymLldlRpo6ODH+4r/8bCIKdqRMNGW0wIDAQAB
  expiration-ms: 3600000
  issuer: auth-service

server:
  port: 8081
```

---

## Full Flow With Fixed Keys

```
Both services start
    Auth Service    → loads private-key + public-key from config ✓
    Employee Service → loads public-key from config ✓

Postman calls Auth Service:
    POST http://localhost:8082/oauth/token
    → JwtTokenProvider.generateToken() signs with PRIVATE key
    → Returns JWT token

Postman calls Employee Service:
    GET http://localhost:8081/api/employees
    Header: Authorization: Bearer <JWT>
    → JwtAuthenticationFilter.init() loaded PUBLIC key at startup
    → Jwts.parser().verifyWith(publicKey) verifies signature ✓
    → Returns employee data
```

---

## Rules

| Rule | Description |
|------|-------------|
| ✅ Generate keys ONCE | Never regenerate unless rotating |
| ✅ Private key in Auth Service only | Never put private key in resource servers |
| ✅ Same public key everywhere | All resource servers must have the same public key |
| ❌ Never commit to Git | Move to env variables or secrets manager in production |

---

## Production Recommendation

Instead of hardcoding in `application.yml`, use environment variables:

```yaml
# application.yml (production)
jwt:
  private-key: ${JWT_PRIVATE_KEY}   # set in environment / secrets manager
  public-key:  ${JWT_PUBLIC_KEY}    # set in environment / secrets manager
```

