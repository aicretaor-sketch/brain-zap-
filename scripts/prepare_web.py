# ads-config.json se www/ads-config.js banata hai (game isi ko padhta hai)
import json
cfg = json.load(open('ads-config.json', encoding='utf-8'))
open('www/ads-config.js', 'w', encoding='utf-8').write('window.ADS_CONFIG=' + json.dumps(cfg) + ';\n')
print('www/ads-config.js ready')
