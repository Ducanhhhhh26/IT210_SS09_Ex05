package sessioncookie.ss09_ex01.config;

import org.jspecify.annotations.Nullable;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;
import sessioncookie.ss09_ex01.config.WebConfig;

public class WebInit extends AbstractAnnotationConfigDispatcherServletInitializer {
    @Override
    protected Class<?> @Nullable [] getRootConfigClasses() {
        return new Class[] { WebConfig.class ,I18NConfiguration.class};
    }

    @Override
    protected Class<?> @Nullable [] getServletConfigClasses() {
        return new Class[0] ;
    }

    @Override
    protected String[] getServletMappings() {
        return new String[] { "/" };
    }
}
