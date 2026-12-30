FROM tomcat:10.1-jdk21-temurin AS build
WORKDIR /build
COPY src/main/java/ java/
COPY src/main/webapp/WEB-INF/lib/ lib/
RUN find java -name '*.java' ! -name '*Test.java' > sources && javac -encoding UTF-8 -cp "/usr/local/tomcat/lib/*:lib/*" -d classes @sources
FROM tomcat:10.1-jdk21-temurin
RUN sed -i 's/port="8080"/port="8080" scheme="https" secure="true" proxyPort="443"/' conf/server.xml
COPY src/main/webapp/ webapps/ROOT/
COPY --from=build /build/classes/ webapps/ROOT/WEB-INF/classes/
ENV JAVA_OPTS="-Xms64m -Xmx240m -Djava.awt.headless=true"
EXPOSE 8080
CMD ["catalina.sh","run"]
