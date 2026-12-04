package com.gomilkyway.cmdline.commands;
import java.util.*;
import java.util.concurrent.Callable;
import com.gomilkyway.profile.adari.user.*;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
@Command(name="register",description="Create a local application account. Passwords are never accepted in process arguments.")
public class Register implements Callable<Integer> {
    @Option(names={"-u","--username"},required=true) private String username;
    @Option(names={"-e","--email"},required=true) private String email;
    @Option(names={"-n","--name"},defaultValue="") private String name;
    @Option(names={"-r","--role"},defaultValue="READER") private UserRole role;
    @Option(names="--password-stdin",description="Read the password from standard input, intended for secret-aware automation.") private boolean stdin;
    private final UserService service;
    public Register(UserService service) { this.service=service; }
    @Override public Integer call() throws Exception {
        if(service.doesUserExist(username)) throw new IllegalArgumentException("Account already exists");
        char[] password;
        if(stdin) password=new String(System.in.readNBytes(1024),java.nio.charset.StandardCharsets.UTF_8).stripTrailing().toCharArray();
        else {
            if(System.console()==null) throw new IllegalStateException("An interactive terminal or --password-stdin is required");
            password=System.console().readPassword("Password: ");
            char[] confirm=System.console().readPassword("Confirm password: ");
            boolean matches=Arrays.equals(password,confirm);Arrays.fill(confirm,'\0');
            if(!matches) throw new IllegalArgumentException("Passwords do not match");
        }
        try {
            UserDTO dto=new UserDTO();dto.setUsername(username);dto.setEmail(email);dto.setName(name);
            dto.setPassword(new String(password));dto.setConfirmPassword(dto.getPassword());
            dto.setRoles(EnumSet.of(UserRole.READER,role));
            var errors=service.validateUser(dto);
            if(errors!=null) throw new IllegalArgumentException("Account validation failed: "+String.join("; ",errors));
            service.registerNewUser(service.getUserFromDTO(dto));
            System.out.println("Application account created");return 0;
        } finally { Arrays.fill(password,'\0'); }
    }
}
