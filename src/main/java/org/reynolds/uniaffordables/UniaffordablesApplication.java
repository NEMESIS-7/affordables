package org.reynolds.uniaffordables;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class UniaffordablesApplication {

    public static void main(String[] args) {

        //PostgreSQL database
        System.setProperty("DB_URL", System.getenv("DB_URL"));
        System.setProperty("DB_USERNAME", System.getenv("DB_USERNAME"));
        System.setProperty("DB_PASSWORD", System.getenv("DB_PASSWORD"));

        System.setProperty("JWT_SECRET", System.getenv("JWT_SECRET"));

        System.setProperty("MAIL_HOST", System.getenv("MAIL_HOST"));
        System.setProperty("MAIL_PORT", System.getenv("MAIL_PORT"));
        System.setProperty("MAIL_USERNAME", System.getenv("MAIL_USERNAME"));
        System.setProperty("MAIL_PASSWORD", System.getenv("MAIL_PASSWORD"));


        System.setProperty("CLOUDINARY_CLOUD_NAME", System.getenv("CLOUDINARY_CLOUD_NAME"));
        System.setProperty("CLOUDINARY_CLOUD_SECRET", System.getenv("CLOUDINARY_CLOUD_SECRET"));
        System.setProperty("CLOUDINARY_CLOUD_KEY", System.getenv("CLOUDINARY_CLOUD_KEY"));

        System.setProperty("REDIS_URL", System.getenv("REDIS_URL"));
        System.setProperty("ARKESEL_API_KEY", System.getenv("ARKESEL_API_KEY"));

/*		System.setProperty("RABBITMQ_USERNAME", System.getenv()()()()()("RABBITMQ_USERNAME"));
		System.setProperty("RABBITMQ_PASSWORD", System.getenv()()()()()("RABBITMQ_PASSWORD"));
		System.setProperty("RABBITMQ_VHOST", System.getenv()()()()()("RABBITMQ_VHOST"));
		System.setProperty("RABBITMQ_HOST", System.getenv()()()()()("RABBITMQ_HOST"));*/

        System.setProperty("SENTRY_AUTH_TOKEN", System.getenv("SENTRY_AUTH_TOKEN"));

        System.setProperty("OAUTH_CLIENT_ID", System.getenv("OAUTH_CLIENT_ID"));
        System.setProperty("OAUTH_PROJECT_ID", System.getenv("OAUTH_PROJECT_ID"));
        System.setProperty("OAUTH_AUTH_URI", System.getenv("OAUTH_AUTH_URI"));
        System.setProperty("OAUTH_TOKEN_URI", System.getenv("OAUTH_TOKEN_URI"));
        System.setProperty("OAUTH_AUTH_PROVIDER_CERT_URI", System.getenv("OAUTH_AUTH_PROVIDER_CERT_URI"));
        System.setProperty("OAUTH_CLIENT_SECRET", System.getenv("OAUTH_CLIENT_SECRET"));

        System.setProperty("ARKESEL_API_KEY", System.getenv("ARKESEL_API_KEY"));

        System.setProperty("OAUTH_CLIENT_ID_IOS", System.getenv("OAUTH_CLIENT_ID_IOS"));
        System.setProperty("OAUTH_CLIENT_ID_ANDROID", System.getenv("OAUTH_CLIENT_ID_ANDROID"));

        SpringApplication.run(UniaffordablesApplication.class, args);
    }

}
