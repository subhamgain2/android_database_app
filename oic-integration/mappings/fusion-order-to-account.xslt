<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="2.0"
  xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
  <!-- Fusion Sales Order (FSCM REST) -> Fusion CX Account upsert -->
  <xsl:output method="xml" indent="yes"/>

  <xsl:template match="/">
    <accountUpsert>
      <OrganizationName>
        <xsl:value-of select="(//BuyingPartyName)[1]"/>
      </OrganizationName>
      <EmailAddress>
        <xsl:value-of select="(//BuyingPartyEmail)[1]"/>
      </EmailAddress>
      <SourceSystemReference>
        <xsl:value-of select="(//OrderNumber)[1]"/>
      </SourceSystemReference>
      <CustomerClassCode>
        <xsl:choose>
          <xsl:when test="number((//OrderedAmount)[1]) &gt; 10000">ENTERPRISE</xsl:when>
          <xsl:otherwise>STANDARD</xsl:otherwise>
        </xsl:choose>
      </CustomerClassCode>
    </accountUpsert>
  </xsl:template>
</xsl:stylesheet>
