package com.example.JWTCode.Security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/*
-Purpose: a Spring Security filter that inspects incoming HTTP requests for a JWT (usually from the Authorization header),
validates it, and if valid sets an Authentication into the SecurityContext so downstream Spring Security can treat the
request as authenticated.
-It extends OncePerRequestFilter so this filter's logic runs at most once per external HTTP request
(prevents duplicate work when the request is forwarded or dispatched multiple times).
*/



@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter

{
    private Logger logger = LoggerFactory.getLogger(OncePerRequestFilter.class);
    @Autowired
    private JWTHelper jwtHelper;


    @Autowired
    private UserDetailsService userDetailsService;
    //Used to load user details (roles/authorities) for creating an Authentication object.

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException
    {
        /*
        * In JwtAuthenticationFilter:
        1.    Reads the Authorization header.
        2.    Strips the "Bearer " prefix to get the token string.
        3.    Validates/parses the token via JWTHelper.
        4.    If valid, builds an Authentication and sets it in the Spring Security
              SecurityContext so downstream code treats the request as authenticated.

            Why the "Bearer " prefix matters
            The header has two parts: the scheme ("Bearer") and the credentials (the token).
            This allows servers to support multiple auth schemes (e.g., Basic, Digest, Bearer) on the same endpoint
            *
            code currently uses requestHeader.substring(7) which assumes the header was "Bearer "
            (note the space).
            That works only if the scheme and space are present and in the expected case/format
            *
            * "Bearer" is the authentication scheme name used in the HTTP Authorization header to indicate a bearer token is being presented.
            * The format is: Authorization: Bearer <token></token>
            *
            * It is defined by RFC 6750 (OAuth 2.0 Bearer Token usage).
            * A bearer token is proof that the caller "bears" (possesses) a token that grants access — possession
            * is sufficient (no additional secret required).
        * */


        String requestHeader = request.getHeader("Authorization");
        //Bearer 2352345235sdfrsfgsdfsdf
        logger.info(" Header :  {}", requestHeader, request.getRequestURL());
        String username = null; // username will extracted from token
        String token = null; //2352345235sdfrsfgsdfsdf

        if (requestHeader != null && requestHeader.startsWith("Bearer"))
        {
            //looking good
            token = requestHeader.substring(7);
            // extracting token value except "Bearer " prefix (with white space)

            try {

                username = this.jwtHelper.getUsernameFromToken(token);

            } catch (IllegalArgumentException e) {
                logger.info("Illegal Argument while fetching the username !!");
                e.printStackTrace();
            } catch (ExpiredJwtException e) {
                logger.info("Given jwt token is expired !!");
                e.printStackTrace();
            } catch (MalformedJwtException e) {
                logger.info("Some changed has done in token !! Invalid Token");
                e.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();

            }


        }
        else  //  if header is null and does not start with "Bearer"
        {
            logger.info("Invalid Header Value !! ");
        }


        // some token value is present except "bearer " AND
        // there is no existing Authentication in the current security context (the request is not already authenticated).
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null)
        {


            //fetch user detail from DB as of now it is static
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);



            Boolean validateToken = this.jwtHelper.validateToken(token, userDetails);
            if (validateToken) {

                //Creates an Authentication object whose principal is the loaded userDetails,
                //no credentials (`null`) and the user's granted authorities (roles/permissions).
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

                //Attaches request metadata (remote address, session id, etc.)
                //to the Authentication so downstream code/logging can access request context.
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                //Stores the Authentication in the thread‑local Spring Security context
                //so the request is treated as authenticated for authorization checks.
                SecurityContextHolder.getContext().setAuthentication(authentication);


            } else {
                logger.info("Validation fails !!");
            }


        }
        filterChain.doFilter(request, response);
    }
}

