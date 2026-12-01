<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="3.0"
  xmlns:mcracl="http://www.mycore.de/xslt/acl"
  xmlns:mcrproperty="http://www.mycore.de/xslt/property"
  xmlns:mirguidancepanel="http://www.mycore.de/xslt/mirguidancepanel"
  xmlns:xs="http://www.w3.org/2001/XMLSchema"
  xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
  exclude-result-prefixes="#all">

  <xsl:function name="mirguidancepanel:is-enabled" as="xs:boolean">
    <xsl:sequence select="mcrproperty:get-boolean('MIR.GuidancePanel.Enabled')" />
  </xsl:function>

  <xsl:function name="mirguidancepanel:is-enabled" as="xs:boolean">
    <xsl:param name="feature" as="xs:string" />
    <xsl:sequence select="mcrproperty:get-boolean(concat('MIR.GuidancePanel.', $feature,'.Enabled'))" />
  </xsl:function>

  <!--
    true if the id is a MyCoRe ID readable by the current user; the id may come from request parameters,
    the format is checked first because checkPermission fails for ids containing a colon
  -->
  <xsl:function name="mirguidancepanel:is-readable" as="xs:boolean">
    <xsl:param name="id" as="xs:string" />
    <xsl:sequence select="matches($id, '^[a-zA-Z][a-zA-Z0-9]*_[a-zA-Z0-9]+_[0-9]+$')
      and mcracl:check-permission($id, 'read')" />
  </xsl:function>

  <!--
    label in the current language, falls back to the default language and then to the first label
  -->
  <xsl:function name="mirguidancepanel:label" as="xs:string">
    <xsl:param name="labels" as="element(label)*" />
    <xsl:param name="current-lang" as="xs:string" />
    <xsl:param name="default-lang" as="xs:string" />
    <xsl:sequence select="string(($labels[lang($current-lang)], $labels[lang($default-lang)], $labels)[1])" />
  </xsl:function>

  <!--
    title in the current language, falls back to the default language and then to the first title, then the default
   -->
  <xsl:function name="mirguidancepanel:title" as="xs:string">
    <xsl:param name="guidance" as="element(guidance)" />
    <xsl:param name="current-lang" as="xs:string" />
    <xsl:param name="default-lang" as="xs:string" />
    <xsl:param name="default" as="xs:string" />
    <xsl:variable name="title" select="mirguidancepanel:label($guidance/title/label, $current-lang, $default-lang)" />
    <xsl:sequence select="mirguidancepanel:non-empty-or-else($title, $default)" />
  </xsl:function>

  <!--
    base-path, falls back to the empty string
  -->
  <xsl:function name="mirguidancepanel:base-path" as="xs:string">
    <xsl:param name="guidance" as="element(guidance)" />
    <xsl:sequence select="normalize-space($guidance/@base)" />
  </xsl:function>

  <!--
    returns the fallback if the value is empty
  -->
  <xsl:function name="mirguidancepanel:non-empty-or-else" as="xs:string">
    <xsl:param name="value" as="xs:string?" />
    <xsl:param name="fallback" as="xs:string" />
    <xsl:sequence select="($value[.], $fallback)[1]" />
  </xsl:function>

  <!--
    select first child element with given name and, preferably, current language or no language
  -->
  <xsl:function name="mirguidancepanel:select-one" as="element()?">
    <xsl:param name="base" as="element()?" />
    <xsl:param name="name" as="xs:string" />
    <xsl:param name="current-lang" as="xs:string" />
    <xsl:sequence select="($base/*[name()=$name][lang($current-lang)], $base/*[name()=$name][not(@xml:lang)])[1]" />
  </xsl:function>

  <!--
    select child elements with given name and current language or no language
  -->
  <xsl:function name="mirguidancepanel:select-all" as="element()*">
    <xsl:param name="base" as="element()?" />
    <xsl:param name="name" as="xs:string" />
    <xsl:param name="current-lang" as="xs:string" />
    <xsl:sequence select="($base/*[name()=$name][lang($current-lang)] | $base/*[name()=$name][not(@xml:lang)])" />
  </xsl:function>

  <!--
   normalizes and removes leading slash, so the value can be appended to, for example $WebApplicationBaseURL
  -->
  <xsl:function name="mirguidancepanel:rel-path" as="xs:string">
    <xsl:param name="path" as="xs:string?" />
    <xsl:variable name="normalized-path" select="normalize-space($path)" />
    <xsl:variable name="rel-path">
      <xsl:if test="$normalized-path">
        <xsl:choose>
          <xsl:when test="starts-with($normalized-path, '/')">
            <xsl:value-of select="substring($normalized-path, 2)" />
          </xsl:when>
          <xsl:otherwise>
            <xsl:value-of select="$normalized-path" />
          </xsl:otherwise>
        </xsl:choose>
      </xsl:if>
    </xsl:variable>
    <xsl:sequence select="$rel-path" />
  </xsl:function>

  <!--
    normalizes and removes leading slash, so the value can be appended to, for example $WebApplicationBaseURL
    and adds trailing slash, so another rel-path or-rel-path-segment can be appended
  -->
  <xsl:function name="mirguidancepanel:rel-path-segment" as="xs:string">
    <xsl:param name="path" as="xs:string?" />
    <xsl:variable name="normalized-path" select="normalize-space($path)" />
    <xsl:variable name="rel-path-segment">
      <xsl:if test="$normalized-path">
        <xsl:choose>
          <xsl:when test="$normalized-path='/'">
            <xsl:value-of select="''" />
          </xsl:when>
          <xsl:when test="starts-with($normalized-path, '/')">
            <xsl:value-of select="substring($normalized-path, 2)" />
          </xsl:when>
          <xsl:otherwise>
            <xsl:value-of select="$normalized-path" />
          </xsl:otherwise>
        </xsl:choose>
        <xsl:if test="not(ends-with($normalized-path, '/'))">
          <xsl:value-of select="'/'" />
        </xsl:if>
      </xsl:if>
    </xsl:variable>
    <xsl:sequence select="$rel-path-segment" />
  </xsl:function>

  <!--
    choose the href for a link element, considering, in order:
    - the href-attribute as an absolute URL
    - the bref-attribute as a relative URL in conjunction with the base URL provided as base-url
      and the base path provided as base
    - the ref-attribute as a relative URL in conjunction with the base URL provided as base-url
    - the file attribute for a file of the derivate in conjunction with the MCRDerivateContentTransformerServlet
    - the default value provided as default
  -->
  <xsl:function name="mirguidancepanel:choose-link-href" as="xs:string">
    <xsl:param name="derivate-id" as="xs:string" />
    <xsl:param name="main-file" as="xs:string" />
    <xsl:param name="link" as="element(link)?" />
    <xsl:param name="base-url" as="xs:string" />
    <xsl:param name="base-path" as="xs:string" />
    <xsl:param name="default" as="xs:string" />
    <xsl:sequence select="mirguidancepanel:extract-url($derivate-id, $main-file, $link,
     $base-url, 'MCRDerivateContentTransformerServlet', $base-path, $default)" />
  </xsl:function>

  <!--
    choose the src for an image element, considering, in order:
    - the href-attribute as an absolute URL
    - the bref-attribute as a relative URL in conjunction with the base URL provided as base-url
      and the base path provided as base
    - the ref-attribute as a relative URL in conjunction with the base URL provided as base-url
    - the file attribute for a file of the derivate in conjunction with the MCRFileNodeServlet
    - the default value provided as default
  -->
  <xsl:function name="mirguidancepanel:choose-image-src" as="xs:string">
    <xsl:param name="derivate-id" as="xs:string" />
    <xsl:param name="main-file" as="xs:string" />
    <xsl:param name="image" as="element(image)?" />
    <xsl:param name="base-url" as="xs:string" />
    <xsl:param name="base-path" as="xs:string" />
    <xsl:param name="default" as="xs:string" />
    <xsl:sequence select="mirguidancepanel:extract-url($derivate-id, $main-file, $image,
     $base-url, 'MCRFileNodeServlet', $base-path, $default)" />
  </xsl:function>

  <xsl:function name="mirguidancepanel:extract-url" as="xs:string" visibility="private">
    <xsl:param name="derivate-id" as="xs:string" />
    <xsl:param name="main-file" as="xs:string" />
    <xsl:param name="element" as="element()?" />
    <xsl:param name="base-url" as="xs:string" />
    <xsl:param name="servlet-name" as="xs:string" />
    <xsl:param name="base-path" as="xs:string" />
    <xsl:param name="default" as="xs:string" />
    <xsl:if test="count(($element/@href, $element/@bref, $element/@ref, $element/@file)) gt 1">
      <xsl:message terminate="no" expand-text="yes">
        Warning: Element {name($element)} in file {$derivate-id}/{$main-file} has conflicting attributes:
        {string-join(($element/@href, $element/@bref, $element/@ref, $element/@file)
        /concat(name(), '=&quot;', normalize-space(.), '&quot;'), ' / ')}.
      </xsl:message>
    </xsl:if>
    <xsl:variable name="url">
      <xsl:choose>
        <xsl:when test="$element/@href">
          <xsl:value-of select="normalize-space($element/@href)" />
        </xsl:when>
        <xsl:when test="$element/@bref">
          <xsl:variable name="bref" select="normalize-space($element/@bref)" />
          <xsl:variable name="path" select="concat(mirguidancepanel:rel-path-segment(normalize-space($base-path)),
            mirguidancepanel:rel-path($bref))" />
          <xsl:value-of select="mirguidancepanel:encode-url($base-url, $path)" />
        </xsl:when>
        <xsl:when test="$element/@ref">
          <xsl:variable name="ref" select="normalize-space($element/@ref)" />
          <xsl:variable name="path" select="mirguidancepanel:rel-path($ref)" />
          <xsl:value-of select="mirguidancepanel:encode-url($base-url, $path)" />
        </xsl:when>
        <xsl:when test="$element/@file">
          <xsl:variable name="servlet-path" select="concat('servlets/', $servlet-name, '/')" />
          <xsl:variable name="file" select="normalize-space($element/@file)" />
          <xsl:variable name="path" select="concat($servlet-path, $derivate-id, '/',
            mirguidancepanel:rel-path($file))" />
          <xsl:value-of select="mirguidancepanel:encode-url($base-url, $path)" />
        </xsl:when>
        <xsl:otherwise>
          <xsl:value-of select="$default" />
        </xsl:otherwise>
      </xsl:choose>
    </xsl:variable>
    <xsl:sequence select="$url" />
  </xsl:function>

  <xsl:function name="mirguidancepanel:encode-url" as="xs:string" visibility="private">
    <xsl:param name="base-url" as="xs:string" />
    <xsl:param name="path" as="xs:string" />
    <xsl:sequence select="concat($base-url, mirguidancepanel:encode-path($path))"/>
  </xsl:function>

  <xsl:function name="mirguidancepanel:encode-path" as="xs:string" visibility="private">
    <xsl:param name="path" as="xs:string" />
    <xsl:sequence select="string-join(tokenize($path, '/') ! encode-for-uri(.), '/')"/>
  </xsl:function>

</xsl:stylesheet>
