/*
 * [y] hybris Platform
 *
 * Copyright (c) 2017 SAP SE or an SAP affiliate company.  All rights reserved.
 *
 * This software is the confidential and proprietary information of SAP
 * ("Confidential Information"). You shall not disclose such Confidential
 * Information and shall use it only in accordance with the terms of the
 * license agreement you entered into with SAP.
 */
package com.klarna.payment.constants;

/**
 * Global class for all Klarnapayment constants. You can add global constants for your extension into this class.
 */
public final class KlarnapaymentConstants extends GeneratedKlarnapaymentConstants
{
	public static final String EXTENSIONNAME = "klarnapayment";

	private KlarnapaymentConstants()
	{
		//empty to avoid instantiating this constant class
	}

	public static final String PLATFORM_LOGO_CODE = "klarnapaymentPlatformLogo";

	public static final String KLARNA_MARKET_COUNTRY_FOR_SITE = "klarna.market.country";
	public static final String KLARNA_MARKET_REGION_FOR_SITE = "klarna.market.region";
	public static final String KLARNA_MARKET_COUNTRY_ALL = "ALL";
	public static final String KLARNA_MARKET_REGION_EUROPE = "EU";
	public static final String KLARNA_MARKET_REGION_AMERICAS = "NA";
	public static final String KLARNA_MARKET_REGION_ASIA_AND_OCEANIA = "OC";
	public static final String KLARNA_MARKET_COUNTRY_NETHERLANDS = "NL";

	public static final String MERCHANT_CONFIRM_PAGE_URL_NOT_FIND = "Coulld Not find URL of merchant confirmation page";
	public static final String KP_MERCHANT_URL_CONFIRMATION = "klarnacheckout.merchant.url.confirmation";
	public static final String KP_MERCHANT_URL_NOTIFICATION = "klarnacheckout.merchant.url.notification";
	public static final String KP_MERCHANT_URL_AUTHORIZATION = "klarnacheckout.merchant.url.authorization";

	public static final String KLARNA_KEC_SCRIPT_URL = "klarna.kec.script.url";
	public static final String KLARNA_SIWK_SCRIPT_URL = "klarna.siwk.script.url";
	public static final String KLARNA_OSM_SCRIPTURL = "klarna.osm.script.url";

	public static final String KLARNA_PRODUCT_PAYMENT = "PAYMENT";
	public static final String KLARNA_PRODUCT_MESSAGING = "MESSAGING";
	public static final String KLARNA_PRODUCT_IDENTITY = "IDENTITY";
	public static final String KLARNA_PAYMENT_STATUS_COMPLETED = "COMPLETED";

	public static final String KLARNA_NETWORK_SESSION_DATA_CONTENT_TYPE_KEY = "klarna.network.session.data.content.type";
	public static final String KLARNA_NETWORK_SESSION_DATA_OPERATION_KEY = "klarna.network.session.data.operation";

	public static final String KLARNA_INTEGRATOR_NAME_KEY = "klarna.integrator.name";
	public static final String KLARNA_INTEGRATOR_MODULE_NAME_KEY = "klarna.integrator.module.name";
	public static final String KLARNA_INTEGRATOR_MODULE_VERSION_KEY = "klarna.integrator.module.version";
	public static final String KLARNA_ORIGINATOR_SAP_NAME_KEY = "klarna.originator.sap.name";
	public static final String KLARNA_ORIGINATOR_SAP_MODULE_NAME_KEY = "klarna.originator.sap.module.name";
	public static final String KLARNA_ORIGINATOR_SAP_MODULE_VERSION_KEY = "klarna.originator.sap.module.version";
	public static final String KLARNA_ORIGINATOR_JAVA_NAME_KEY = "klarna.originator.java.name";
	public static final String KLARNA_ORIGINATOR_JAVA_MODULE_NAME_KEY = "klarna.originator.java.module.name";
	public static final String KLARNA_ORIGINATOR_JAVA_MODULE_VERSION_KEY = "klarna.originator.java.module.version";

	public static final String KLARNA_NETWORK_DATA = "klarna_network_data";
	public static final String KLARNA_NETWORK_SESSION_TOKEN = "klarna_network_session_token";
	public static final String KLARNA_EVENT_DATA = "klarna_event_data";

}
