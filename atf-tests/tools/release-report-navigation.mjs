const strategy = /(?<![!\\])\[[^\]\r\n]+\]\(\.\.\/\.\.\/\.\.\/docs\/testing\/README\.md\)/;

export function linksToTestingStrategy(text) {
  let fence;
  const visible = text.replace(/<!--[^]*?(?:-->|$)/gu,'');
  for (const line of visible.split(/\r?\n/u)) {
    const marker = /^ {0,3}(`{3,}|~{3,})(.*)$/u.exec(line);
    if (marker) {
      if (!fence) fence = marker[1];
      else if (marker[1][0] === fence[0] && marker[1].length >= fence.length && !marker[2].trim()) fence = undefined;
    } else if (!fence && !/^(?: {4}|\t)/u.test(line) && strategy.test(line.replace(/(?<!`)(`+).*?(?<!`)\1(?!`)/gu,''))) {
      return true;
    }
  }
  return false;
}
