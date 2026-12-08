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
    select first child element with given name and the current language,
    falls back to the default language and then to the first label
  -->
  <xsl:function name="mirguidancepanel:select-one" as="element()?">
    <xsl:param name="elements" as="element()*" />
    <xsl:param name="current-lang" as="xs:string" />
    <xsl:param name="default-lang" as="xs:string" />
    <xsl:sequence select="($elements[lang($current-lang)], $elements[lang($default-lang)], $elements)[1]" />
  </xsl:function>

  <!--
    selects string value of the label in the current language,
    falls back to the default language and then to the first label
    or the provided default, if the selected label is empty
  -->
  <xsl:function name="mirguidancepanel:label" as="xs:string">
    <xsl:param name="labels" as="element(label)*" />
    <xsl:param name="current-lang" as="xs:string" />
    <xsl:param name="default-lang" as="xs:string" />
    <xsl:param name="default" as="xs:string?" />
    <xsl:variable name="label" select="string(mirguidancepanel:select-one($labels, $current-lang, $default-lang))" />
    <xsl:sequence select="mirguidancepanel:non-empty-or-else($label, $default)" />
  </xsl:function>

  <!--
    alias-path, falls back to the empty string if aliases are not enabeled or nor alias is configured
  -->
  <xsl:function name="mirguidancepanel:alias-path" as="xs:string?">
    <xsl:param name="mycoreobject" as="element(mycoreobject)" />
      <xsl:if test="mcrproperty:get-boolean('MIR.Alias.Enabled')">
        <xsl:variable name="alias-prefix" select="mcrproperty:get('MIR.Alias.Prefix')" />
        <xsl:if test="$alias-prefix">
          <xsl:variable name="first-alias-prefix" select="normalize-space(tokenize($alias-prefix, ',')[1])" />
          <xsl:variable name="alias" select="$mycoreobject/service/servflags/servflag[@type='alias']" />
          <xsl:if test="$first-alias-prefix and $alias">
            <xsl:sequence select="mirguidancepanel:encode-path(concat($first-alias-prefix, '/', $alias))" />
          </xsl:if>
        </xsl:if>
      </xsl:if>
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
   normalizes and removes leading slash, so the value can be appended to, for example $WebApplicationBaseURL
  -->
  <xsl:function name="mirguidancepanel:rel-path" as="xs:string">
    <xsl:param name="path" as="xs:string?" />
    <xsl:variable name="normalized-path" select="normalize-space($path)" />
    <xsl:choose>
      <xsl:when test="starts-with($normalized-path, '/')">
        <xsl:sequence select="substring($normalized-path, 2)" />
      </xsl:when>
      <xsl:otherwise>
        <xsl:sequence select="$normalized-path" />
      </xsl:otherwise>
    </xsl:choose>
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
    choose the href for a link element, using the first configured attribute:
    - href: as an absolute URL
    - ref: relative URL, relative to {base-url}
    - aref: relative URL, relative to {base-url}/{alias-path} (URL-encodes all segments of {aref})
    - file: relative url, relative to {base-url}/MCRDerivateContentTransformerServlet/{derivate-id} (URL-encodes all segments of {file})
    returns an empty sequence if the attribute value is empty (or, in case of aref, if no alias path was provided)
    falls back to {base-url}/default-path, if none of these attributes are configured and a default path was provided
  -->
  <xsl:function name="mirguidancepanel:choose-link-href" as="xs:string?">
    <xsl:param name="derivate-id" as="xs:string" />
    <xsl:param name="main-file" as="xs:string" />
    <xsl:param name="link" as="element(link)?" />
    <xsl:param name="base-url" as="xs:string" />
    <xsl:param name="alias-path" as="xs:string?" />
    <xsl:param name="default-path" as="xs:string?" />
    <xsl:sequence select="mirguidancepanel:extract-url($derivate-id, $main-file, $link,
     $base-url, 'MCRDerivateContentTransformerServlet', $alias-path, $default-path)" />
  </xsl:function>

  <!--
    choose the src for an image element, using the first configured attribute:
    - href: as an absolute URL
    - ref: relative URL, relative to {base-url}
    - aref: relative URL, relative to {base-url}/{alias-path} (URL-encodes all segments of {aref}) ()
    - file: relative url, relative to {base-url}/MCRFileNodeServlet/{derivate-id} (URL-encodes all segments of {file})
    falls back to {base-url}/default-path, if none of these attributes are configured and a default path was provided
  -->
  <xsl:function name="mirguidancepanel:choose-image-src" as="xs:string?">
    <xsl:param name="derivate-id" as="xs:string" />
    <xsl:param name="main-file" as="xs:string" />
    <xsl:param name="image" as="element(image)?" />
    <xsl:param name="base-url" as="xs:string" />
    <xsl:param name="alias-path" as="xs:string?" />
    <xsl:param name="default-path" as="xs:string?" />
    <xsl:sequence select="mirguidancepanel:extract-url($derivate-id, $main-file, $image,
     $base-url, 'MCRFileNodeServlet', $alias-path, $default-path)" />
  </xsl:function>

  <xsl:function name="mirguidancepanel:extract-url" as="xs:string?" visibility="private">
    <xsl:param name="derivate-id" as="xs:string" />
    <xsl:param name="main-file" as="xs:string" />
    <xsl:param name="element" as="element()?" />
    <xsl:param name="base-url" as="xs:string" />
    <xsl:param name="servlet-name" as="xs:string" />
    <xsl:param name="alias-path" as="xs:string?" />
    <xsl:param name="default-path" as="xs:string?" />
    <xsl:variable name="href" select="$element/@href" />
    <xsl:variable name="ref" select="$element/@ref" />
    <xsl:variable name="aref" select="$element/@aref" />
    <xsl:variable name="file" select="$element/@file" />
    <xsl:if test="count(($href, $ref, $aref, $file)) gt 1">
      <xsl:message terminate="no" expand-text="yes">
        Warning: Element {name($element)} in file {$derivate-id}/{$main-file} has conflicting attributes:
        {string-join(($href, $ref, $aref, $file)
        /concat(name(), '=&quot;', normalize-space(.), '&quot;'), ' / ')}.
      </xsl:message>
    </xsl:if>
    <xsl:choose>
      <xsl:when test="$href">
        <xsl:value-of select="normalize-space($href)" />
      </xsl:when>
      <xsl:when test="$ref">
        <xsl:sequence select="concat($base-url,
            mirguidancepanel:rel-path($ref))" />
      </xsl:when>
      <xsl:when test="$aref">
        <xsl:if test="$alias-path">
          <xsl:sequence select="concat($base-url, mirguidancepanel:rel-path-segment($alias-path),
             mirguidancepanel:encode-path(mirguidancepanel:rel-path($aref)))" />
        </xsl:if>
      </xsl:when>
      <xsl:when test="$file">
        <xsl:variable name="servlet-path" select="concat('servlets/', $servlet-name, '/')" />
        <xsl:sequence select="concat($base-url, $servlet-path, $derivate-id, '/',
            mirguidancepanel:encode-path(mirguidancepanel:rel-path($file)))" />
      </xsl:when>
      <xsl:when test="$default-path">
        <xsl:sequence select="concat($base-url,
            mirguidancepanel:rel-path($default-path))" />
      </xsl:when>
    </xsl:choose>
  </xsl:function>

  <xsl:function name="mirguidancepanel:encode-path" as="xs:string" visibility="private">
    <xsl:param name="path" as="xs:string" />
    <xsl:sequence select="string-join(tokenize($path, '/') ! encode-for-uri(.), '/')"/>
  </xsl:function>

</xsl:stylesheet>
