package org.apache.maven.repository.internal;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.maven.model.Dependency;
import org.apache.maven.model.DependencyManagement;
import org.apache.maven.model.DistributionManagement;
import org.apache.maven.model.License;
import org.apache.maven.model.Model;
import org.apache.maven.model.Prerequisites;
import org.apache.maven.model.Repository;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.artifact.ArtifactType;
import org.eclipse.aether.artifact.ArtifactTypeRegistry;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.artifact.DefaultArtifactType;
import org.eclipse.aether.graph.Exclusion;
import org.eclipse.aether.resolution.ArtifactDescriptorResult;

public class ArtifactDescriptorReaderDelegate {
   public void populateResult(RepositorySystemSession session, ArtifactDescriptorResult result, Model model) {
      ArtifactTypeRegistry stereotypes = session.getArtifactTypeRegistry();

      for (Repository r : model.getRepositories()) {
         result.addRepository(ArtifactDescriptorUtils.toRemoteRepository(r));
      }

      for (Dependency dependency : model.getDependencies()) {
         result.addDependency(this.convert(dependency, stereotypes));
      }

      DependencyManagement mgmt = model.getDependencyManagement();
      if (mgmt != null) {
         for (Dependency dependency : mgmt.getDependencies()) {
            result.addManagedDependency(this.convert(dependency, stereotypes));
         }
      }

      Map<String, Object> properties = new LinkedHashMap<>();
      Prerequisites prerequisites = model.getPrerequisites();
      if (prerequisites != null) {
         properties.put("prerequisites.maven", prerequisites.getMaven());
      }

      List<License> licenses = model.getLicenses();
      properties.put("license.count", licenses.size());

      for (int i = 0; i < licenses.size(); i++) {
         License license = licenses.get(i);
         properties.put("license." + i + ".name", license.getName());
         properties.put("license." + i + ".url", license.getUrl());
         properties.put("license." + i + ".comments", license.getComments());
         properties.put("license." + i + ".distribution", license.getDistribution());
      }

      result.setProperties(properties);
      this.setArtifactProperties(result, model);
   }

   private org.eclipse.aether.graph.Dependency convert(Dependency dependency, ArtifactTypeRegistry stereotypes) {
      ArtifactType stereotype = stereotypes.get(dependency.getType());
      if (stereotype == null) {
         stereotype = new DefaultArtifactType(dependency.getType());
      }

      boolean system = dependency.getSystemPath() != null && !dependency.getSystemPath().isEmpty();
      Map<String, String> props = null;
      if (system) {
         props = Collections.singletonMap("localPath", dependency.getSystemPath());
      }

      Artifact artifact = new DefaultArtifact(
         dependency.getGroupId(), dependency.getArtifactId(), dependency.getClassifier(), null, dependency.getVersion(), props, stereotype
      );
      List<Exclusion> exclusions = new ArrayList<>(dependency.getExclusions().size());

      for (org.apache.maven.model.Exclusion exclusion : dependency.getExclusions()) {
         exclusions.add(this.convert(exclusion));
      }

      return new org.eclipse.aether.graph.Dependency(
         artifact, dependency.getScope(), dependency.getOptional() != null ? dependency.isOptional() : null, exclusions
      );
   }

   private Exclusion convert(org.apache.maven.model.Exclusion exclusion) {
      return new Exclusion(exclusion.getGroupId(), exclusion.getArtifactId(), "*", "*");
   }

   private void setArtifactProperties(ArtifactDescriptorResult result, Model model) {
      String downloadUrl = null;
      DistributionManagement distMgmt = model.getDistributionManagement();
      if (distMgmt != null) {
         downloadUrl = distMgmt.getDownloadUrl();
      }

      if (downloadUrl != null && !downloadUrl.isEmpty()) {
         Artifact artifact = result.getArtifact();
         Map<String, String> props = new HashMap<>(artifact.getProperties());
         props.put("downloadUrl", downloadUrl);
         result.setArtifact(artifact.setProperties(props));
      }
   }
}
