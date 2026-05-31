<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="2.0"
  xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
  <!--
    OIC Map activity: Order (ERP / event payload) -> CRM CustomerUpsert
    Source root: /payload or /order depending on trigger
  -->
  <xsl:output method="xml" indent="yes"/>

  <xsl:template match="/">
    <customerUpsert>
      <email>
        <xsl:value-of select="(//customerEmail | //payload/customerEmail)[1]"/>
      </email>
      <fullName>
        <xsl:value-of select="(//customerName | //payload/customerName)[1]"/>
      </fullName>
      <externalReference>
        <xsl:value-of select="(//orderId | //payload/orderId)[1]"/>
      </externalReference>
      <segment>
        <xsl:choose>
          <xsl:when test="number((//amount | //payload/amount)[1]) &gt; 1000">ENTERPRISE</xsl:when>
          <xsl:otherwise>STANDARD</xsl:otherwise>
        </xsl:choose>
      </segment>
    </customerUpsert>
  </xsl:template>
</xsl:stylesheet>
