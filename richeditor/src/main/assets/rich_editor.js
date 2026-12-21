/**
 * Copyright (C) 2020 Wasabeef
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

/**
 * See about document.execCommand: https://developer.mozilla.org/en-US/docs/Web/API/Document/execCommand
 */

var RE = {};

RE.currentSelection = {
    "startContainer": 0,
    "startOffset": 0,
    "endContainer": 0,
    "endOffset": 0};

RE.editor = document.getElementById('editor');

document.addEventListener("selectionchange", function() { RE.backuprange(); });

// Initializations
RE.callback = function() {
    window.location.href = "re-callback://" + encodeURIComponent(RE.getHtml());
}

RE.setHtml = function(contents) {
    RE.editor.innerHTML = decodeURIComponent(contents.replace(/\+/g, '%20'));
}

RE.getHtml = function() {
    return RE.editor.innerHTML;
}

RE.getText = function() {
    return RE.editor.innerText;
}

RE.setBaseTextColor = function(color) {
    RE.editor.style.color  = color;
}

RE.setBaseFontSize = function(size) {
    RE.editor.style.fontSize = size;
}

RE.setPadding = function(left, top, right, bottom) {
  RE.editor.style.paddingLeft = left;
  RE.editor.style.paddingTop = top;
  RE.editor.style.paddingRight = right;
  RE.editor.style.paddingBottom = bottom;
}

RE.setBackgroundColor = function(color) {
    document.body.style.backgroundColor = color;
}

RE.setBackgroundImage = function(image) {
    RE.editor.style.backgroundImage = image;
}

RE.setWidth = function(size) {
    RE.editor.style.minWidth = size;
}

RE.setHeight = function(size) {
    RE.editor.style.height = size;
}

RE.setTextAlign = function(align) {
    RE.editor.style.textAlign = align;
}

RE.setVerticalAlign = function(align) {
    RE.editor.style.verticalAlign = align;
}

RE.setPlaceholder = function(placeholder) {
    RE.editor.setAttribute("placeholder", placeholder);
}

RE.setInputEnabled = function(inputEnabled) {
    RE.editor.contentEditable = String(inputEnabled);
}

RE.undo = function() {
    document.execCommand('undo', false, null);
}

RE.redo = function() {
    document.execCommand('redo', false, null);
}

/* Increase and Decrease Font Size : version 1
RE.increaseSize = function() {
    var fs = RE.getSelectedFontSize();
    if(fs!=null && fs<7) {
        fs++;
        document.execCommand('fontSize', false, fs);
    }
}

RE.decreaseSize = function() {
    var fs = RE.getSelectedFontSize();
    if(fs!=null && fs>1) {
        fs--;
        document.execCommand('fontSize', false, fs);
    }
}
*/

/* Increase and Decrease Font Size : version 2
RE.increaseSize = function() {
    var selection = window.getSelection().getRangeAt(0).cloneContents();
    var span = document.createElement('span');
    span.appendChild(selection);
    var wrapSpan = '<span style="font-size:1.1em">'+span.innerHTML+'</span>';
    document.execCommand('insertHTML', false, wrapSpan);
}

RE.decreaseSize = function() {
    var selection = window.getSelection().getRangeAt(0).cloneContents();
    var span = document.createElement('span');
    span.appendChild(selection);
    var wrapSpan = '<span style="font-size:0.9em">'+span.innerHTML+'</span>';
    document.execCommand('insertHTML', false, wrapSpan);
}
*/

RE.increaseSize = function() {
    RE.updateFontSize('1.1em');
}

RE.decreaseSize = function() {
    RE.updateFontSize('0.9em');
}

RE.updateFontSize = function(fontSize) {
    var selection = window.getSelection();
    if (selection.rangeCount > 0) {
        var range = selection.getRangeAt(0);
        var container = document.createElement('div');
        container.appendChild(range.cloneContents());

        // Check if the selected content is already wrapped in a <span> with the desired style
        var span = container.querySelector('span[style="font-size:'+fontSize+'"]');
        if (!span) {
            // If not, wrap the content with a new <span> element
            span = document.createElement('span');
            span.style.fontSize = fontSize;
            span.appendChild(range.cloneContents());

            // Replace the selection with the new <span> element
            range.deleteContents();
            range.insertNode(span);
        }
        else {
            // If the content is already wrapped, update its font size
            span.style.fontSize = fontSize;
        }
    }
}

RE.setBold = function() {
    document.execCommand('bold', false, null);
}

RE.setItalic = function() {
    document.execCommand('italic', false, null);
}

RE.setSubscript = function() {
    document.execCommand('subscript', false, null);
}

RE.setSuperscript = function() {
    document.execCommand('superscript', false, null);
}

RE.setStrikeThrough = function() {
    document.execCommand('strikeThrough', false, null);
}

RE.setUnderline = function() {
    document.execCommand('underline', false, null);
}

RE.setBullets = function() {
    document.execCommand('insertUnorderedList', false, null);
}

RE.setNumbers = function() {
    document.execCommand('insertOrderedList', false, null);
}

RE.selectAll = function() {
    document.execCommand('selectAll', false, null);
}

RE.clear = function() {
    document.execCommand('delete', false, null);
}

RE.setTextColor = function(color) {
    RE.restorerange();
    document.execCommand("styleWithCSS", null, true);
    document.execCommand('foreColor', false, color);
    document.execCommand("styleWithCSS", null, false);
    document.getSelection().removeAllRanges();
}

RE.setTextBackgroundColor = function(color) {
    RE.restorerange();
    document.execCommand("styleWithCSS", null, true);
    document.execCommand('hiliteColor', false, color);
    document.execCommand("styleWithCSS", null, false);
    document.getSelection().removeAllRanges();
}

RE.setFontSize = function(fontSize){
    document.execCommand("fontSize", false, fontSize);
}

RE.setHeading = function(heading) {
    document.execCommand('formatBlock', false, '<h'+heading+'>');
}

RE.setIndent = function() {
    document.execCommand('indent', false, null);
}

RE.setOutdent = function() {
    document.execCommand('outdent', false, null);
}

RE.setJustifyLeft = function() {
    document.execCommand('justifyLeft', false, null);
}

RE.setJustifyCenter = function() {
    document.execCommand('justifyCenter', false, null);
}

RE.setJustifyRight = function() {
    document.execCommand('justifyRight', false, null);
}

RE.setJustify = function() {
    document.execCommand('justifyFull', false, null);
}

RE.setBlockquote = function() {
    document.execCommand('formatBlock', false, '<blockquote>');
}

RE.insertImage = function(url, alt) {
    var html = '<img src="' + url + '" alt="' + alt + '" />';
    RE.insertHTML(html);
}

RE.insertImageW = function(url, alt, width) {
    var html = '<img src="' + url + '" alt="' + alt + '" width="' + width + '"/>';
    RE.insertHTML(html);
}

RE.insertImageWH = function(url, alt, width, height) {
    var html = '<img src="' + url + '" alt="' + alt + '" width="' + width + '" height="' + height +'"/>';
    RE.insertHTML(html);
}

RE.insertVideo = function(url, alt) {
    var html = '<video src="' + url + '" controls></video><br>';
    RE.insertHTML(html);
}

RE.insertVideoW = function(url, width) {
    var html = '<video src="' + url + '" width="' + width + '" controls></video><br>';
    RE.insertHTML(html);
}

RE.insertVideoWH = function(url, width, height) {
    var html = '<video src="' + url + '" width="' + width + '" height="' + height + '" controls></video><br>';
    RE.insertHTML(html);
}

RE.insertAudio = function(url, alt) {
    var html = '<audio src="' + url + '" controls></audio><br>';
    RE.insertHTML(html);
}

RE.insertYoutubeVideo = function(url) {
    var html = '<iframe width="100%" height="100%" src="' + url + '" frameborder="0" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture" allowfullscreen></iframe><br>'
    RE.insertHTML(html);
}

RE.insertYoutubeVideoW = function(url, width) {
    var html = '<iframe width="' + width + '" src="' + url + '" frameborder="0" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture" allowfullscreen></iframe><br>'
    RE.insertHTML(html);
}

RE.insertYoutubeVideoWH = function(url, width, height) {
    var html = '<iframe width="' + width + '" height="' + height + '" src="' + url + '" frameborder="0" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture" allowfullscreen></iframe><br>'
    RE.insertHTML(html);
}

RE.insertHTML = function(html) {
    RE.restorerange();
    document.execCommand('insertHTML', false, html);
}

RE.insertLink = function(url, title) {
    RE.restorerange();
    var sel = document.getSelection();
    if (sel.toString().length == 0) {
        document.execCommand("insertHTML",false,"<a href='"+url+"'>"+title+"</a>");
    } else if (sel.rangeCount) {
       var el = document.createElement("a");
       el.setAttribute("href", url);
       el.setAttribute("title", title);

       var range = sel.getRangeAt(0).cloneRange();
       range.surroundContents(el);
       sel.removeAllRanges();
       sel.addRange(range);
   }
    RE.callback();
}

RE.setTodo = function(text) {
    var html = '<input type="checkbox" name="'+ text +'" value="'+ text +'"/> &nbsp;';
    document.execCommand('insertHTML', false, html);
}

RE.prepareInsert = function() {
    RE.backuprange();
}

RE.backuprange = function(){
    var selection = window.getSelection();
    if (selection.rangeCount > 0) {
      var range = selection.getRangeAt(0);
      RE.currentSelection = {
          "startContainer": range.startContainer,
          "startOffset": range.startOffset,
          "endContainer": range.endContainer,
          "endOffset": range.endOffset
      };
      window.AndroidInterface.onTextSelected(selection.toString());
    }
}

RE.restorerange = function(){
    var selection = window.getSelection();
    selection.removeAllRanges();
    var range = document.createRange();
    range.setStart(RE.currentSelection.startContainer, RE.currentSelection.startOffset);
    range.setEnd(RE.currentSelection.endContainer, RE.currentSelection.endOffset);
    selection.addRange(range);
}

RE.enabledEditingItems = function(e) {
    var items = [];
    if (document.queryCommandState('bold')) {
        items.push('bold');
    }
    if (document.queryCommandState('italic')) {
        items.push('italic');
    }
    if (document.queryCommandState('subscript')) {
        items.push('subscript');
    }
    if (document.queryCommandState('superscript')) {
        items.push('superscript');
    }
    if (document.queryCommandState('strikeThrough')) {
        items.push('strikeThrough');
    }
    if (document.queryCommandState('underline')) {
        items.push('underline');
    }
    if (document.queryCommandState('insertOrderedList')) {
        items.push('orderedList');
    }
    if (document.queryCommandState('insertUnorderedList')) {
        items.push('unorderedList');
    }
    if (document.queryCommandState('justifyCenter')) {
        items.push('justifyCenter');
    }
    if (document.queryCommandState('justifyFull')) {
        items.push('justifyFull');
    }
    if (document.queryCommandState('justifyLeft')) {
        items.push('justifyLeft');
    }
    if (document.queryCommandState('justifyRight')) {
        items.push('justifyRight');
    }
    if (document.queryCommandState('insertHorizontalRule')) {
        items.push('horizontalRule');
    }
    var formatBlock = document.queryCommandValue('formatBlock');
    if (formatBlock.length > 0) {
        items.push(formatBlock);
    }

    window.location.href = "re-state://" + encodeURI(items.join(','));
}

RE.focus = function() {
    var range = document.createRange();
    range.selectNodeContents(RE.editor);
    range.collapse(false);
    var selection = window.getSelection();
    selection.removeAllRanges();
    selection.addRange(range);
    RE.editor.focus();
}

RE.blurFocus = function() {
    RE.editor.blur();
}

RE.removeFormat = function() {
    document.execCommand('removeFormat', false, null);
}

// Event Listeners
RE.editor.addEventListener("input", RE.callback);
RE.editor.addEventListener("keyup", function(e) {
    var KEY_LEFT = 37, KEY_RIGHT = 39;
    if (e.which == KEY_LEFT || e.which == KEY_RIGHT) {
        RE.enabledEditingItems(e);
    }
});
RE.editor.addEventListener("click", RE.enabledEditingItems);

RE.getSelectedFontSize = function() {
    var fontSize = null;
    if (window.getSelection) {
        var selection = window.getSelection();
        if (selection.rangeCount > 0) {
            var range = selection.getRangeAt(0);
            var selectedElement = range.commonAncestorContainer.parentElement;
            fontSize = window.getComputedStyle(selectedElement, null).getPropertyValue('font-size');
            fontSize = RE.getFontSizeMapping(fontSize)
        }
    }
    return fontSize;
}

RE.getFontSizeMapping = function(pixelSize) {
    const sizes = ['10px', '13px', '16px', '18px', '24px', '32px', '48px']; // Example font sizes in pixels
    const index = sizes.findIndex(size => size === pixelSize); // Find the index of the pixel size in the array
    if (index !== -1) {
        return index + 1; // Return the index plus one to match the predefined sizes (1 to 7)
    }
    return null; // Return null if no match found
}

document.addEventListener("paste", function (e) {
  e.preventDefault();

  var raw = AndroidInterface.getClipboardText();
  AndroidInterface.logWebScript("Raw => " + raw);
  if (raw && raw.length > 0) {
    var clean = sanitizeHTML(raw);
    AndroidInterface.logWebScript("Cleaned => " + clean);

    try {
      document.execCommand("insertHTML", false, clean);
    } catch (err) {
      document.execCommand("insertText", false, clean);
    }
  }
});

/**
 * Sanitizer: removes Word/Docs junk formatting
 */
function sanitizeHTML(input) {
  if (!input) return "";

  // quick remove of o:p fragments (Word can be tricky for parser)
  input = input.replace(/<o:p>\s*<\/o:p>/gi, "");
  input = input.replace(/<o:p>.*?<\/o:p>/gi, " "); // replace with space if they contained content

  // Parse into DOM
  var parser = new DOMParser();
  var doc = parser.parseFromString(input, "text/html");
  var body = doc.body;

  // 1) Remove comments (including StartFragment/EndFragment)
  var walker = doc.createTreeWalker(body, NodeFilter.SHOW_COMMENT, null, false);
  var comments = [];
  while (walker.nextNode()) comments.push(walker.currentNode);
  comments.forEach(function(c) { c.parentNode && c.parentNode.removeChild(c); });

  // helper: clean style string, keep only color/background/font-size, drop font-family & mso-* props
  function cleanStyle(styleStr) {
    if (!styleStr) return null;
    var parts = styleStr.split(";").map(function(s){ return s.trim(); }).filter(Boolean);
    var keep = [];
    parts.forEach(function(part) {
      var idx = part.indexOf(":");
      if (idx === -1) return;
      var prop = part.slice(0, idx).trim().toLowerCase();
      var val  = part.slice(idx + 1).trim();
      if (!prop) return;
      // drop any mso-* or font-family or font shorthand
      if (prop.indexOf("mso-") === 0) return;
      if (prop === "font-family" || prop === "font") return;
      // keep only these properties
      if (prop === "color" || prop === "background" || prop === "background-color" || prop === "font-size") {
        // normalize background-color -> background
        var normalizedProp = (prop === "background-color") ? "background" : prop;
        keep.push(normalizedProp + ":" + val);
      }
    });
    return keep.length ? keep.join(";") : null;
  }

  // whitelist tags - others will be unwrapped (keeps their inner content)
  var allowedTags = {
    "b":1,"i":1,"u":1,"p":1,"br":1,"span":1,"div":1,
    "strong":1,"em":1,"ul":1,"ol":1,"li":1,"sub":1,"sup":1
  };

  // Walk all elements (snapshot array so we can modify the DOM)
  var all = Array.from(body.querySelectorAll("*"));
  for (var i = 0; i < all.length; i++) {
    var el = all[i];
    var tag = el.tagName.toLowerCase();

    // --- Remove <body> wrapper handled by using doc.body (no-op here) ---

    // --- Remove class=MsoNormal or any Mso* class on <p> or others ---
    if (el.hasAttribute("class")) {
      var cls = el.getAttribute("class") || "";
      // if contains Mso* remove that class attribute entirely (Word-only classes)
      if (/Mso/i.test(cls)) {
        el.removeAttribute("class");
      }
    }

    // --- Remove attributes that are "font related" or MSO or empty ---
    // iterate attributes backwards so removals don't break the loop
    for (var j = el.attributes.length - 1; j >= 0; j--) {
      var attr = el.attributes[j];
      var name = (attr.name || "").toLowerCase();
      var val  = (attr.value || "").trim();

      // drop lang (if you want to keep language, remove this branch)
      if (name === "lang") {
        el.removeAttribute(attr.name);
        continue;
      }

      // drop face attribute (old font attribute)
      if (name === "face") {
        el.removeAttribute(attr.name);
        continue;
      }

      // drop any mso-* attribute (rare as plain attributes, but safe)
      if (name.indexOf("mso-") === 0) {
        el.removeAttribute(attr.name);
        continue;
      }

      // style is handled below
      if (name === "style") continue;

      // if attribute value is empty, drop it
      if (val === "") {
        el.removeAttribute(attr.name);
      }
    }

    // --- Clean style attribute (keep only color/background/font-size) ---
    var style = el.getAttribute("style");
    if (style) {
      var newStyle = cleanStyle(style);
      if (newStyle) {
        el.setAttribute("style", newStyle);
      } else {
        el.removeAttribute("style");
      }
    }

    // --- If tag is not in whitelist, unwrap it (preserve children) ---
    if (!allowedTags[tag]) {
      // unwrap: replace el with its children
      var parent = el.parentNode;
      while (el.firstChild) parent.insertBefore(el.firstChild, el);
      parent.removeChild(el);
      continue; // this element is removed, next
    }

    // --- Special: <span> with no attributes should be unwrapped ---
    if (tag === "span" && el.attributes.length === 0) {
      var p = el.parentNode;
      while (el.firstChild) p.insertBefore(el.firstChild, el);
      p.removeChild(el);
      continue;
    }

    // --- Ensure <p> doesn't carry odd class names (already removed Mso above) ---
    if (tag === "p") {
      if (el.hasAttribute("class")) {
        // if any leftover class is empty or only whitespace remove it
        if (!el.getAttribute("class").trim()) el.removeAttribute("class");
      }
    }
  } // end loop

  // Final serialize - this will auto-close any unclosed tags
  var cleaned = body.innerHTML || "";

  // Tidy whitespace a bit (optional)
  cleaned = cleaned.replace(/^\s+|\s+$/g, "");
  return cleaned;
}