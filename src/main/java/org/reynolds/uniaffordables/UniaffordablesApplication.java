package org.reynolds.uniaffordables;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class UniaffordablesApplication {

    public static void main(String[] args) {

        Dotenv dotenv = Dotenv.configure().load();
        //PostgreSQL database
        System.setProperty("DB_URL", dotenv.get("DB_URL"));
        System.setProperty("DB_USERNAME", dotenv.get("DB_USERNAME"));
        System.setProperty("DB_PASSWORD", dotenv.get("DB_PASSWORD"));

        System.setProperty("JWT_SECRET", dotenv.get("JWT_SECRET"));

        System.setProperty("MAIL_HOST", dotenv.get("MAIL_HOST"));
        System.setProperty("MAIL_PORT", dotenv.get("MAIL_PORT"));
        System.setProperty("MAIL_USERNAME", dotenv.get("MAIL_USERNAME"));
        System.setProperty("MAIL_PASSWORD", dotenv.get("MAIL_PASSWORD"));


        System.setProperty("CLOUDINARY_CLOUD_NAME", dotenv.get("CLOUDINARY_CLOUD_NAME"));
        System.setProperty("CLOUDINARY_CLOUD_SECRET", dotenv.get("CLOUDINARY_CLOUD_SECRET"));
        System.setProperty("CLOUDINARY_CLOUD_KEY", dotenv.get("CLOUDINARY_CLOUD_KEY"));

        System.setProperty("REDIS_URL", dotenv.get("REDIS_URL"));
        System.setProperty("ARKESEL_API_KEY", dotenv.get("ARKESEL_API_KEY"));

/*		System.setProperty("RABBITMQ_USERNAME", dotenv.get()()()()("RABBITMQ_USERNAME"));
		System.setProperty("RABBITMQ_PASSWORD", dotenv.get()()()()("RABBITMQ_PASSWORD"));
		System.setProperty("RABBITMQ_VHOST", dotenv.get()()()()("RABBITMQ_VHOST"));
		System.setProperty("RABBITMQ_HOST", dotenv.get()()()()("RABBITMQ_HOST"));*/

        System.setProperty("SENTRY_AUTH_TOKEN", dotenv.get("SENTRY_AUTH_TOKEN"));

        System.setProperty("OAUTH_CLIENT_ID", dotenv.get("OAUTH_CLIENT_ID"));
        System.setProperty("OAUTH_PROJECT_ID", dotenv.get("OAUTH_PROJECT_ID"));
        System.setProperty("OAUTH_AUTH_URI", dotenv.get("OAUTH_AUTH_URI"));
        System.setProperty("OAUTH_TOKEN_URI", dotenv.get("OAUTH_TOKEN_URI"));
        System.setProperty("OAUTH_AUTH_PROVIDER_CERT_URI", dotenv.get("OAUTH_AUTH_PROVIDER_CERT_URI"));
        System.setProperty("OAUTH_CLIENT_SECRET", dotenv.get("OAUTH_CLIENT_SECRET"));

        System.setProperty("ARKESEL_API_KEY", dotenv.get("ARKESEL_API_KEY"));

        System.setProperty("OAUTH_CLIENT_ID_IOS", dotenv.get("OAUTH_CLIENT_ID_IOS"));
        System.setProperty("OAUTH_CLIENT_ID_ANDROID", dotenv.get("OAUTH_CLIENT_ID_ANDROID"));

        SpringApplication.run(UniaffordablesApplication.class, args);
    }

}
