package io.github.eyebora.metcha.api.greeting;

/** 인사 서비스. */
public interface GreetingService {

	GreetingOutSvo greet(GreetingInSvo in);
}
