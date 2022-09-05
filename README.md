# springboot集成旧版本的oauth2

## 版本说明
- spring之前有个Spring Security OAuth项目（即spring-security-oauth2）和Spring Security OAuth Boot 2 auto-configuration项目（即spring-security-oauth2-autoconfigure）
- 2022.06.01发布了这两个项目已结束生命周期的blog：https://spring.io/blog/2022/06/01/spring-security-oauth-reaches-end-of-life
- spring-cloud-starter-oauth2，当前最新版本2.2.5.RELEASE，最后发布时间2021.04.22
- spring-security-oauth2-autoconfigure，当前最新版本2.6.8，发布时间是2022.05.20
- spring-security-oauth2，当前最新版本2.5.2.RELEASE，发布时间是2022.04.21

## 当前项目的版本
- springboot：2.2.6.RELEASE
- spring-cloud-starter-oauth2：2.2.5.RELEASE
- spring-cloud-security：2.2.5.RELEASE

## WARING
在spring cloud 2020.0.0版本之前，spring cloud，spring security，spring boot都有提供对oauth2的实现，
并且oauth2授权服务和资源服务的代码是一起的，
从2020.0.0版本之后，spring将oauth2的实现统一到了spring security项目下，并在一段时间中移除了oauth2授权服务的实现，
所以spring cloud自从2020.0.0（含）以上版本就移除了spring-cloud-security-dependencies依赖，
从2020.0.0版本开始，无法引入spring-cloud-starter-oauth2，
移除了oauth2授权服务的实现后，社区反对声音较大，spring倾听了社区的声音，继续提供oauth2授权服务的实现
本次实现将其分离为一个独立的project：Spring Authorization Server，由spring security团队领导，使用此project的依赖为：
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
`
此依赖已包含了spring-cloud-starter-security（内部已依赖spring-cloud-security）、
spring-security-oauth2-autoconfigure（内部已依赖spring-security-oauth2，spring-security-jwt）

更多详细信息：http://www.javaboy.org/2020/0828/spring-security-oauth2.html

## TODO
- 退出登录
- 资源服务器取消授权
- 自定义认证和授权页面