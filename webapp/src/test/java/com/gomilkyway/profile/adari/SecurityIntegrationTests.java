package com.gomilkyway.profile.adari;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTests {
    MockMvc mvc;
    @Autowired org.springframework.web.context.WebApplicationContext context;
    @org.junit.jupiter.api.BeforeEach void setup() {
        mvc = org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup(context)
                .apply(org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity()).build();
    }
    @Test void publishedPagesArePublic() throws Exception {
        mvc.perform(get("/get/allpages")).andExpect(status().isOk()).andExpect(content().json("[]"));
    }
    @Test void foreignOriginCannotReadApi() throws Exception {
        mvc.perform(get("/get/allpages").header("Origin","https://attacker.invalid")).andExpect(status().isForbidden());
    }
    @Test void exactFrontendOriginIsAllowed() throws Exception {
        mvc.perform(get("/get/allpages").header("Origin","https://www.ariadari.com"))
            .andExpect(status().isOk()).andExpect(header().string("Access-Control-Allow-Origin","https://www.ariadari.com"));
    }
    @Test void anonymousCannotReachAdmin() throws Exception {
        mvc.perform(get("/admin/pages")).andExpect(status().is3xxRedirection());
    }
    @Test void readerCannotReachAdmin() throws Exception {
        mvc.perform(get("/admin/pages").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("reader").authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("READER")))).andExpect(status().isForbidden());
    }
    @Test void adminPostStillRequiresCsrf() throws Exception {
        mvc.perform(post("/admin/page/savepage").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("admin").authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ADMIN"))).param("title","x")).andExpect(status().isForbidden());
    }
    @Test void registrationAndUserEnumerationStayDisabled() throws Exception {
        mvc.perform(post("/register").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("admin").authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ADMIN"))).with(csrf()).param("roles","ADMIN")).andExpect(status().isForbidden());
        mvc.perform(get("/allusers").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("admin").authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ADMIN")))).andExpect(status().isForbidden());
        mvc.perform(get("/actuator/env").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("admin").authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ADMIN")))).andExpect(status().isForbidden());
    }
}
