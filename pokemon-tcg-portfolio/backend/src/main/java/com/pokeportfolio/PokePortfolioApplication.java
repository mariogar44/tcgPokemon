package com.pokeportfolio;
import org.springframework.boot.SpringApplication; import org.springframework.boot.autoconfigure.SpringBootApplication; import org.springframework.cache.annotation.EnableCaching;
@SpringBootApplication @EnableCaching public class PokePortfolioApplication { public static void main(String[] args){ SpringApplication.run(PokePortfolioApplication.class,args); } }
