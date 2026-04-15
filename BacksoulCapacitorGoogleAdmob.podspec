require 'json'

package = JSON.parse(File.read(File.join(__dir__, 'package.json')))

Pod::Spec.new do |s|
  s.name = 'BacksoulCapacitorGoogleAdmob'
  s.version = package['version']
  s.summary = package['description']
  s.license = 'MIT'
  s.homepage = package['homepage']
  s.author = package['author']
  s.source = { :git => 'https://github.com/backsoul/capacitor-google-admob.git', :tag => s.version.to_s }
  s.source_files = 'ios/Sources/**/*.{swift,h,m}'
  s.ios.deployment_target = '15.0'
  s.swift_version = '5.1'
  s.static_framework = true
  s.dependency 'Capacitor'
  s.dependency 'Google-Mobile-Ads-SDK', '~> 12.14'
end
