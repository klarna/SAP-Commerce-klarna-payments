package com.klarna.payment.util;

import static java.lang.System.getProperty;

import de.hybris.platform.acceleratorservices.urlresolver.SiteBaseUrlResolutionService;
import de.hybris.platform.basecommerce.model.site.BaseSiteModel;
import de.hybris.platform.commercefacades.product.data.ImageData;
import de.hybris.platform.commercefacades.product.data.ProductData;
import de.hybris.platform.converters.Populator;
import de.hybris.platform.core.model.c2l.CurrencyModel;
import de.hybris.platform.core.model.order.AbstractOrderEntryModel;
import de.hybris.platform.core.model.order.AbstractOrderModel;
import de.hybris.platform.core.model.product.ProductModel;
import de.hybris.platform.servicelayer.i18n.CommonI18NService;
import de.hybris.platform.site.BaseSiteService;
import de.hybris.platform.util.Config;
import de.hybris.platform.util.TaxValue;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

import javax.annotation.Resource;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.klarna.integration.dto.KlarnaClientSystemDTO;
import com.klarna.integration.dto.KlarnaIntegrationMetaDataDTO;
import com.klarna.integration.dto.KlarnaWebClientSystemDTO;
import com.klarna.payment.constants.KlarnapaymentConstants;
import com.klarna.payment.facades.KlarnaConfigFacade;

public final class KlarnaServicesUtil
{

	protected static final Logger LOG = LoggerFactory.getLogger(KlarnaServicesUtil.class);

	private static final int TAX_FACTOR = 10000;

	@Resource(name = "klarnaConfigFacade")
	private KlarnaConfigFacade klarnaConfigFacade;

	@Resource(name = "productPrimaryImagePopulator")
	private Populator<ProductModel, ProductData> productPrimaryImagePopulator;

	@Resource(name = "klarnaObjectMapper")
	protected ObjectMapper objectMapper;

	@Resource(name = "commonI18NService")
	private CommonI18NService commonI18NService;

	@Resource(name = "baseSiteService")
	protected BaseSiteService baseSiteService;

	@Resource(name = "siteBaseUrlResolutionService")
	protected SiteBaseUrlResolutionService siteBaseUrlResolutionService;

	public KlarnaIntegrationMetaDataDTO getKlarnaMetaData()
	{
		final KlarnaIntegrationMetaDataDTO metaData = new KlarnaIntegrationMetaDataDTO();

		final KlarnaClientSystemDTO integrator = new KlarnaClientSystemDTO();
		integrator.setName(Config.getParameter(KlarnapaymentConstants.KLARNA_INTEGRATOR_NAME_KEY));
		integrator.setModuleName(Config.getParameter(KlarnapaymentConstants.KLARNA_INTEGRATOR_MODULE_NAME_KEY));
		integrator.setModuleVersion(Config.getParameter(KlarnapaymentConstants.KLARNA_INTEGRATOR_MODULE_VERSION_KEY));
		metaData.setIntegrator(integrator);

		final List<KlarnaClientSystemDTO> originators = new ArrayList<>();

		final KlarnaClientSystemDTO originatorSAP = new KlarnaClientSystemDTO();
		originatorSAP.setName(Config.getParameter(KlarnapaymentConstants.KLARNA_ORIGINATOR_SAP_NAME_KEY));
		originatorSAP.setModuleName(Config.getParameter(KlarnapaymentConstants.KLARNA_ORIGINATOR_SAP_MODULE_NAME_KEY));
		originatorSAP.setModuleVersion(getSAPModuleVersion());
		originators.add(originatorSAP);

		final KlarnaClientSystemDTO originatorJava = new KlarnaClientSystemDTO();
		originatorJava.setName(Config.getParameter(KlarnapaymentConstants.KLARNA_ORIGINATOR_JAVA_NAME_KEY));
		originatorJava.setModuleName(getJavaModuleName());
		originatorJava.setModuleVersion(getJavaModuleVersion());
		originators.add(originatorJava);

		metaData.setOriginators(originators);

		return metaData;
	}

	public String getKlarnaWebIntegrator()
	{
		final KlarnaWebClientSystemDTO integrator = new KlarnaWebClientSystemDTO();
		integrator.setName(Config.getParameter(KlarnapaymentConstants.KLARNA_INTEGRATOR_NAME_KEY));
		integrator.setModuleName(Config.getParameter(KlarnapaymentConstants.KLARNA_INTEGRATOR_MODULE_NAME_KEY));
		integrator.setModuleVersion(Config.getParameter(KlarnapaymentConstants.KLARNA_INTEGRATOR_MODULE_VERSION_KEY));
		return convertRequestDtoToString(integrator);
	}

	public String getKlarnaWebOriginators()
	{
		final List<KlarnaWebClientSystemDTO> originators = new ArrayList<>();

		final KlarnaWebClientSystemDTO originatorSAP = new KlarnaWebClientSystemDTO();
		originatorSAP.setName(Config.getParameter(KlarnapaymentConstants.KLARNA_ORIGINATOR_SAP_NAME_KEY));
		originatorSAP.setModuleName(Config.getParameter(KlarnapaymentConstants.KLARNA_ORIGINATOR_SAP_MODULE_NAME_KEY));
		originatorSAP.setModuleVersion(getSAPModuleVersion());
		originators.add(originatorSAP);

		final KlarnaWebClientSystemDTO originatorJava = new KlarnaWebClientSystemDTO();
		originatorJava.setName(Config.getParameter(KlarnapaymentConstants.KLARNA_ORIGINATOR_JAVA_NAME_KEY));
		originatorJava.setModuleName(getJavaModuleName());
		originatorJava.setModuleVersion(getJavaModuleVersion());
		originators.add(originatorJava);

		return convertRequestDtoToString(originators);

	}

	public String getProductImageURL(final ProductModel product)
	{
		String imageURL = null;
		final ProductData productData = new ProductData();
		productPrimaryImagePopulator.populate(product, productData);
		if (productData.getImages() != null)
		{
			final Iterator<ImageData> it = productData.getImages().iterator();
			while (it.hasNext())
			{
				final ImageData id = it.next();
				if ("product".equalsIgnoreCase(id.getFormat()))
				{
					return id.getUrl();
				}
				imageURL = id.getUrl();
			}
		}
		return imageURL;
	}

	public Long calculateTotalAmount(final AbstractOrderModel source)
	{
		if (klarnaConfigFacade.isNorthAmerianKlarnaPayment())
		{
			final double grandTotalPrice = source.getTotalPrice().doubleValue() + source.getTotalTax().doubleValue();
			return KlarnaConversionUtils.getKlarnaLongValue(Double.valueOf(grandTotalPrice));
		}
		else
		{
			final double grandTotalPrice = source.getTotalPrice().doubleValue();
			return KlarnaConversionUtils.getKlarnaLongValue(Double.valueOf(grandTotalPrice));
		}
	}

	public Long getOrderEntryTaxAmount(final AbstractOrderEntryModel entry, final String currencyCode)
	{
		final TaxValue tax = getTaxValue(entry.getTaxValues(), currencyCode);
		final Double appliedValue = Double.valueOf(tax.getAppliedValue());
		return KlarnaConversionUtils.getKlarnaLongValue(appliedValue);
	}

	public Long calculateDeliveryTaxAmount(final AbstractOrderModel order)
	{
		final TaxValue tax = getTaxValue(order.getTotalTaxValues());
		final Long taxRate = getTaxRate(tax);
		final Long deliveryCost = KlarnaConversionUtils.getKlarnaLongValue(order.getDeliveryCost());
		long deliveryTaxAmount = 0L;
		if (klarnaConfigFacade.isNorthAmerianKlarnaPayment())
		{
			deliveryTaxAmount = deliveryCost.longValue() * taxRate.intValue() / TAX_FACTOR;
		}
		else
		{
			deliveryTaxAmount = deliveryCost.longValue() - deliveryCost.longValue() * TAX_FACTOR / (TAX_FACTOR + taxRate.intValue());
		}
		return Long.valueOf(deliveryTaxAmount);
	}

	public TaxValue getTaxValue(final Collection<TaxValue> taxes)
	{
		if (taxes != null)
		{
			if (taxes.size() == 1)
			{
				final TaxValue tax = taxes.iterator().next();
				if (tax.isAbsolute())
				{
					LogHelper.debugLog(LOG, "System does not accept absolute tax for the order");
					throw new IllegalArgumentException("System does not accept absolute tax for the order");
				}
				return tax;

			}
			if (taxes.size() > 1)
			{
				LogHelper.debugLog(LOG, "System does not accept multiple tax for the order");

				throw new IllegalArgumentException("System does not accept multiple tax for the order");
			}
		}
		final CurrencyModel currentCurrency = commonI18NService.getCurrentCurrency();
		return new TaxValue("Empty Tax", 0.0D, false, currentCurrency != null ? currentCurrency.getIsocode() : null);
	}

	private Long getTaxRate(final TaxValue tax)
	{
		return KlarnaConversionUtils.getKlarnaIntValue(Double.valueOf(tax.getValue()));
	}

	public TaxValue getTaxValue(final Collection<TaxValue> taxes, final String currencyCode)
	{
		if (taxes != null)
		{
			if (taxes.size() == 1)
			{
				final TaxValue tax = taxes.iterator().next();
				if (tax.isAbsolute())
				{
					if (LOG.isWarnEnabled())
					{
						LOG.warn("System does not accept absolute tax for the order");
					}
					throw new IllegalArgumentException("System does not accept absolute tax for the order");
				}
				return tax;

			}
			if (taxes.size() > 1)
			{
				if (LOG.isWarnEnabled())
				{
					LOG.warn("System does not accept multiple tax for the order");
				}
				throw new IllegalArgumentException("System does not accept multiple tax for the order");
			}
		}

		return new TaxValue("Empty Tax", 0.0D, false, currencyCode);
	}

	public String convertRequestDtoToString(final Object requestDto)
	{
		String requestString = null;
		try
		{
			requestString = objectMapper.writeValueAsString(requestDto);
		}
		catch (final JsonProcessingException e)
		{
			LOG.error("JSON processing exception", e);
		}
		return requestString;
	}

	public <T> T convertResponseByteArrayToDto(final byte[] response, final Class<T> dtoClass)
	{
		try
		{
			return objectMapper.readValue(response, dtoClass);
		}
		catch (final Exception e)
		{
			LOG.error("Exception in parsing byte[] to DTO class " + dtoClass.getName() + " ::", e);
		}
		return null;
	}

	public <T> T convertResponseStringToDto(final String response, final Class<T> dtoClass)
	{
		try
		{
			if (StringUtils.isNotEmpty(response))
			{
				return objectMapper.readValue(response, dtoClass);
			}
		}
		catch (final Exception e)
		{
			LOG.error("Exception in parsing response string to DTO class " + dtoClass.getName() + " ::", e);
		}
		return null;
	}

	public String getAbsoluteUrl(final String url)
	{
		try
		{
			if (new URI(url).isAbsolute())
			{
				LOG.debug("The URL is already absolute :: " + url);
				return url;
			}
			final BaseSiteModel baseSite = baseSiteService.getCurrentBaseSite();
			if (baseSite != null)
			{
				return siteBaseUrlResolutionService.getWebsiteUrlForSite(baseSite, true, url);
			}
			else
			{
				LOG.debug("Error! Current Base Site is NOT available. Cannot get absolute path for url " + url);
			}
		}
		catch (final Exception e)
		{
			LOG.error("Error getting absolute path for url " + url + " ", e);
		}
		return null;
	}


	protected String getSAPModuleVersion()
	{
		final String sapCommerceBuildVersion = Config.getParameter("build.version");
		if (StringUtils.isNotBlank(sapCommerceBuildVersion))
		{
			return StringUtils.upperCase(sapCommerceBuildVersion);
		}
		else
		{
			LogHelper.debugLog(LOG,
					"SAP Commerce build version is not available. Hence reading the property value configured in the Plugin.");
			return Config.getParameter(KlarnapaymentConstants.KLARNA_ORIGINATOR_SAP_MODULE_VERSION_KEY);
		}
	}

	protected String getJavaModuleVersion()
	{
		final String javaVersion = getProperty("java.version");
		if (StringUtils.isNotBlank(javaVersion))
		{
			return StringUtils.upperCase(javaVersion);
		}
		else
		{
			LogHelper.debugLog(LOG, "Java version is not available. Hence reading the property value configured in the Plugin.");
			return Config.getParameter(KlarnapaymentConstants.KLARNA_ORIGINATOR_JAVA_MODULE_VERSION_KEY);
		}
	}

	protected String getJavaModuleName()
	{
		final String javaName = getProperty("java.vendor");
		if (StringUtils.isNotBlank(javaName))
		{
			return StringUtils.upperCase(StringUtils.replace(javaName, " ", "_"));
		}
		else
		{
			LogHelper.debugLog(LOG, "Java vendor name is not available. Hence reading the property value configured in the Plugin.");
			return Config.getParameter(KlarnapaymentConstants.KLARNA_ORIGINATOR_JAVA_MODULE_NAME_KEY);
		}
	}

}
