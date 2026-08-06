package com.ambika.invoiceSaas.util;

import org.slf4j.Logger;

public final class LogUtil {

	private LogUtil() {
	}

	public static void logMethodEntry(Logger logger, String className, String methodName) {

		logger.info("ENTER :: -> " + className, methodName);
	}

	public static void logMethodExit(Logger logger, String className, String methodName) {

		logger.info("EXIT ::  -> " + className, methodName);
	}

	public static void logInfo(Logger logger, String message) {

		logger.info(message);
	}

	public static void logWarn(Logger logger, String message) {

		logger.warn(message);
	}

	public static void logError(Logger logger, String message, Exception exception) {

		logger.error(message, exception);
	}

}