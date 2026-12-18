// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.path;

import org.apache.maven.model.Site;
import org.apache.maven.model.DistributionManagement;
import org.apache.maven.model.Scm;
import org.apache.maven.model.building.ModelBuildingRequest;
import org.apache.maven.model.Model;
import javax.inject.Inject;
import javax.inject.Singleton;
import javax.inject.Named;

@Named
@Singleton
public class DefaultModelUrlNormalizer implements ModelUrlNormalizer
{
    @Inject
    private UrlNormalizer urlNormalizer;
    
    public DefaultModelUrlNormalizer setUrlNormalizer(final UrlNormalizer urlNormalizer) {
        this.urlNormalizer = urlNormalizer;
        return this;
    }
    
    @Override
    public void normalize(final Model model, final ModelBuildingRequest request) {
        if (model == null) {
            return;
        }
        model.setUrl(this.normalize(model.getUrl()));
        final Scm scm = model.getScm();
        if (scm != null) {
            scm.setUrl(this.normalize(scm.getUrl()));
            scm.setConnection(this.normalize(scm.getConnection()));
            scm.setDeveloperConnection(this.normalize(scm.getDeveloperConnection()));
        }
        final DistributionManagement dist = model.getDistributionManagement();
        if (dist != null) {
            final Site site = dist.getSite();
            if (site != null) {
                site.setUrl(this.normalize(site.getUrl()));
            }
        }
    }
    
    private String normalize(final String url) {
        return this.urlNormalizer.normalize(url);
    }
}
