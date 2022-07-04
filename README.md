# springboot集成oauth2

## 版本
- springboot：2.2.6.RELEASE
- spring-cloud-starter-oauth2：2.2.5.RELEASE
- spring-cloud-security：2.2.5.RELEASE

## WARING
spring cloud自从2020.0.0（含）以上版本就移除了spring-cloud-security-dependencies依赖，
所以从2020.0.0版本开始，无法引入spring-cloud-starter-oauth2，
oauth2授权服务分离为一个独立的project：Spring Authorization Server，使用此project的依赖为：
`
<dependency>
    <groupId>org.springframework.security</groupId>
    <artifactId>spring-security-oauth2-authorization-server</artifactId>
    <version>0.3.1</version>
</dependency>
`
假如你坚持要使用spring-cloud-starter-oauth2，将spring cloud的版本降到Hoxton.SR12，依赖为：
`
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-oauth2</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-security</artifactId>
</dependency>
`